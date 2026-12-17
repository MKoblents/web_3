document.addEventListener("DOMContentLoaded", () => {
    const section = document.getElementById("batchUpload");
    const input = document.getElementById("batchFile");
    const choose = document.getElementById("chooseBatchFile");
    const retry = document.getElementById("retryBatchUpload");
    const status = document.getElementById("batchUploadStatus");

    let upload = null;
    let busy = false;

    function showStatus(message, kind) {
        status.textContent = message;
        status.classList.toggle("field-error", kind === "error");
        status.classList.toggle("success-message", kind === "success");
    }

    function describeError(code, result) {
        if (code === 401 || code === 403) {
            return "Обновите страницу и попробуйте ещё раз.";
        }
        if (code === 413) {
            return "Файл слишком большой. Максимальный размер — 128 КиБ.";
        }
        if (code === 409) {
            return "Не удалось повторить отправку: содержимое не совпадает с предыдущим запросом.";
        }
        if (code === 400 && result?.details?.length) {
            const {index, field, message} = result.details[0];
            return `Пакет не сохранён. Точка №${index + 1}, поле ${field}: ${message}.`;
        }
        if (code === 400) {
            return "Пакет не сохранён. Проверьте формат JSON и количество точек (от 1 до 500).";
        }
        return "Не удалось обработать файл.";
    }

    async function send() {
        if (busy || !upload) {
            return;
        }

        busy = true;
        choose.disabled = true;
        retry.hidden = true;
        showStatus(`Отправляется файл «${upload.file.name}»…`);

        let results;
        try {
            const response = await fetch(section.dataset.endpoint, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "X-CSRF-Token": document.querySelector('meta[name="csrf-token"]').content,
                    "Idempotency-Key": upload.key
                },
                body: upload.file,
                signal: AbortSignal.timeout(30000)
            });

            if (response.status >= 500) {
                throw new Error("Server error");
            }

            if (!response.ok) {
                const error = await response.json().catch(() => null);
                showStatus(describeError(response.status, error), "error");
                upload = null;
                return;
            }

            results = await response.json();
            if (!Array.isArray(results)) {
                throw new Error("Expected an array of check results");
            }
        } catch {
            showStatus("Не удалось получить ответ сервера. Повторите отправку, чтобы не создать дубликаты.", "error");
            retry.hidden = false;
            return;
        } finally {
            busy = false;
            choose.disabled = false;
        }

        upload = null;
        showStatus(`Проверено точек: ${results.length}. Результаты сохранены в истории.`, "success");
        if (!isHistoryMode() && `${results[0]?.areaVersionId}` !== getCurrentAreaTransform()?.id) {
            checkRefresh.enqueue("area", "history");
        } else {
            checkRefresh.enqueue("history");
        }
    }

    choose.addEventListener("click", () => input.click());
    retry.addEventListener("click", send);
    input.addEventListener("change", () => {
        const file = input.files[0];
        input.value = "";
        if (!file || busy) {
            return;
        }

        upload = null;
        retry.hidden = true;
        if (!/\.json$/i.test(file.name)) {
            showStatus("Выберите файл с расширением .json.", "error");
            return;
        }
        if (file.size === 0) {
            showStatus("Файл пуст.", "error");
            return;
        }

        const key = Array.from(crypto.getRandomValues(new Uint32Array(4)), part => part.toString(16)).join("-");
        upload = {file, key};
        send();
    });
});
