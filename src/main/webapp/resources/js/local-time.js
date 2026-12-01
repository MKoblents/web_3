document.addEventListener("DOMContentLoaded", () => {
    const formatter = new Intl.DateTimeFormat("ru-RU", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit",
        hourCycle: "h23"
    });
    const timeZone = formatter.resolvedOptions().timeZone || "UTC";
    const selector = "time[datetime], [data-browser-time-zone], [data-time-zone-label], [data-time-zone-export]";

    function localize(element) {
        if (element.matches("time[datetime]")) {
            const iso = element.dateTime.replace(/(\.\d{3})\d+(?=Z$)/, "$1");
            const instant = new Date(iso);
            if (Number.isFinite(instant.getTime())) {
                element.textContent = formatter.format(instant);
                element.title = timeZone;
            }
        } else if (element.hasAttribute("data-browser-time-zone")) {
            element.value = timeZone;
        } else if (element.hasAttribute("data-time-zone-label")) {
            element.textContent = timeZone;
        } else {
            const url = new URL(element.href);
            url.searchParams.set("timeZone", timeZone);
            element.href = url.href;
        }
    }

    function localizeWithin(root) {
        if (root.matches(selector)) {
            localize(root);
        }
        root.querySelectorAll(selector).forEach(localize);
    }

    const main = document.querySelector("main");
    const observer = new MutationObserver(records => {
        for (const record of records) {
            for (const node of record.addedNodes) {
                if (node instanceof Element) {
                    localizeWithin(node);
                }
            }
        }
    });

    localizeWithin(main);
    observer.observe(main, {childList: true, subtree: true});
});
