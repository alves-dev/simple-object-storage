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

  document.querySelectorAll('[data-file-drop]').forEach((dropZone) => {
    const input = dropZone.querySelector('input[type="file"]');
    const selected = dropZone.querySelector('[data-selected-files]');
    const form = dropZone.closest('form');
    const filename = form?.querySelector('[data-single-file-only]');
    const filenameHint = form?.querySelector('[data-single-file-hint]');
    const sourceUrl = form?.querySelector('[data-source-url]');
    const filenameLabel = filename?.closest('label');
    const sourceUrlLabel = sourceUrl?.closest('label');
    if (!input || !selected) return;
    const updateAvailability = () => {
      const count = (input.files || []).length;
      const hasLocalFiles = count > 0;
      const multiple = count > 1;
      if (filename) {
        filename.disabled = multiple;
        if (multiple) filename.value = '';
      }
      filenameLabel?.classList.toggle('is-disabled', multiple);
      if (filenameHint && multiple) filenameHint.textContent = 'Disabled when multiple files are selected.';
      if (filenameHint && !multiple) filenameHint.textContent = 'Available for a single file only.';
      if (sourceUrl) sourceUrl.disabled = hasLocalFiles;
      sourceUrlLabel?.classList.toggle('is-disabled', hasLocalFiles);
    };
    const renderSelected = () => {
      const names = Array.from(input.files || []).map((file) => file.name);
      selected.textContent = names.length ? names.join(', ') : 'No files selected';
      updateAvailability();
    };
    input.addEventListener('change', renderSelected);
    ['dragenter', 'dragover'].forEach((eventName) => dropZone.addEventListener(eventName, (event) => {
      event.preventDefault();
      dropZone.classList.add('is-dragging');
    }));
    ['dragleave', 'drop'].forEach((eventName) => dropZone.addEventListener(eventName, (event) => {
      event.preventDefault();
      dropZone.classList.remove('is-dragging');
    }));
    dropZone.addEventListener('drop', (event) => {
      if (event.dataTransfer?.files?.length) {
        input.files = event.dataTransfer.files;
        renderSelected();
      }
    });
  });
})();
