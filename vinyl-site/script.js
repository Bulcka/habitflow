document.addEventListener('DOMContentLoaded', () => {
    const tabs = document.querySelectorAll('.tab-btn');
    const contents = document.querySelectorAll('.tab-content');

    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            // Убираем активный класс у всех кнопок и блоков контента
            tabs.forEach(t => {
                t.classList.remove('active');
                t.setAttribute('aria-selected', 'false');
            });
            contents.forEach(c => c.classList.remove('active'));

            // Делаем активной нажатую кнопку
            tab.classList.add('active');
            tab.setAttribute('aria-selected', 'true');

            // Показываем соответствующий блок контента
            const contentId = tab.getAttribute('data-tab');
            document.getElementById(contentId).classList.add('active');
        });
    });

    // Форма только для вёрстки: не даём странице перезагрузиться при отправке
    const form = document.getElementById('contact-form');
    const status = document.getElementById('form-status');
    form.addEventListener('submit', (event) => {
        event.preventDefault();
        status.textContent = 'Это учебная форма: данные никуда не отправляются.';
    });
});
