(() => {
  document.querySelectorAll('[data-confirm]').forEach((form) => {
    form.addEventListener('submit', (event) => {
      if (!window.confirm(form.dataset.confirm)) event.preventDefault();
    });
  });

  document.querySelectorAll('.copy-button').forEach((button) => {
    button.addEventListener('click', async () => {
      const target = button.dataset.copyTarget
        ? document.getElementById(button.dataset.copyTarget)
        : null;
      const value = target ? (target.value || target.textContent) : button.dataset.copy;
      if (!value) return;
      try {
        if (navigator.clipboard && window.isSecureContext) {
          await navigator.clipboard.writeText(value.trim());
        } else {
          const field = document.createElement('textarea');
          field.value = value.trim();
          field.style.position = 'fixed';
          field.style.opacity = '0';
          document.body.appendChild(field);
          field.select();
          document.execCommand('copy');
          field.remove();
        }
        const original = button.textContent;
        button.textContent = 'Copied';
        window.setTimeout(() => { button.textContent = original; }, 1400);
      } catch (_) {
        if (target) {
          target.focus();
          target.select();
        }
        button.textContent = 'Select and copy';
      }
    });
  });
})();
