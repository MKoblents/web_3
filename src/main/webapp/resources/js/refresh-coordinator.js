function createRefreshCoordinator(isManualBusy, buttonFor, showError) {
    const pending = new Set();
    let inFlight = null;
    let timer = null;
    let retryDelay = 500;

    function process() {
        if (timer !== null || inFlight !== null || isManualBusy() || pending.size === 0) {
            return;
        }

        const job = pending.values().next().value;
        const button = document.getElementById(buttonFor(job));
        if (!button) {
            return;
        }

        pending.delete(job);
        inFlight = job;
        button.click();
    }

    return {
        enqueue(...jobs) {
            jobs.forEach(job => pending.add(job));
            process();
        },
        process,
        isBusy() {
            return inFlight !== null;
        },
        succeed() {
            inFlight = null;
            retryDelay = 500;
            showError("");
            process();
        },
        fail() {
            if (inFlight === null) {
                return;
            }
            pending.add(inFlight);
            inFlight = null;
            showError("Не удалось обновить данные. Повторяем запрос…");
            timer = setTimeout(() => {
                timer = null;
                process();
            }, retryDelay);
            retryDelay = Math.min(retryDelay * 2, 15000);
        }
    };
}
