document.addEventListener("DOMContentLoaded", function () {

    const sidebar = document.getElementById("sidebar");
    const toggle = document.getElementById("sidebarToggle");

    if (!sidebar || !toggle) {
        return;
    }

    toggle.addEventListener("click", function () {
        sidebar.classList.toggle("open");
    });

    document.addEventListener("click", function (event) {

        if (window.innerWidth >= 992) {
            return;
        }

        if (!sidebar.contains(event.target) &&
            !toggle.contains(event.target)) {

            sidebar.classList.remove("open");
        }
    });

});