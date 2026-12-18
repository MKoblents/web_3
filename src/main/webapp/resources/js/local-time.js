function formatLocalTimes() {
    const formatter = new Intl.DateTimeFormat("ru-RU", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit"
    });

    document.querySelectorAll("time.local-time[datetime]").forEach((element) => {
        const date = new Date(element.dateTime);
        if (!Number.isNaN(date.getTime())) {
            element.textContent = formatter.format(date);
        }
    });
}

document.addEventListener("DOMContentLoaded", formatLocalTimes);
