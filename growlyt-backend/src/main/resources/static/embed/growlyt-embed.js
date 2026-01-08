/**
 * Growlyt Embed Form Widget (INT-165)
 *
 * A lightweight, production-ready JavaScript widget for embedding Growlyt forms
 * on external websites. Supports multiple embed methods, styling customization,
 * and full analytics tracking.
 *
 * Usage Methods:
 *
 * 1. HTML Embed (Recommended):
 *    <div id="growlyt-form-{formId}" data-form-id="{formId}"></div>
 *    <script src="https://cdn.growlyt.site/embed.js" async></script>
 *
 * 2. Script Embed:
 *    <script>
 *      (function(w,d,s,o,f,js,fjs){
 *        w['GrowlytForm']=o;w[o]=w[o]||function(){(w[o].q=w[o].q||[]).push(arguments)};
 *        js=d.createElement(s),fjs=d.getElementsByTagName(s)[0];
 *        js.id=o;js.src=f;js.async=1;fjs.parentNode.insertBefore(js,fjs);
 *      }(window,document,'script','glf','https://cdn.growlyt.site/embed.js'));
 *      glf('init', '{formId}');
 *    </script>
 *
 * 3. Iframe Embed:
 *    <iframe src="https://embed.growlyt.site/form/{formId}"
 *            width="100%" height="500" frameborder="0"></iframe>
 *
 * @version 1.0.0
 * @license MIT
 */
(function(window, document, undefined) {
    'use strict';

    // Configuration
    var CONFIG = {
        apiBaseUrl: 'https://api.growlyt.site',
        embedBaseUrl: 'https://embed.growlyt.site',
        version: '1.0.0',
        cssLoaded: false,
        debug: false
    };

    // State management
    var state = {
        forms: {},
        initialized: false,
        queue: []
    };

    // Utility functions
    var utils = {
        /**
         * Generate unique ID
         */
        generateId: function() {
            return 'glf_' + Math.random().toString(36).substr(2, 9);
        },

        /**
         * Deep merge objects
         */
        merge: function(target, source) {
            for (var key in source) {
                if (source.hasOwnProperty(key)) {
                    if (typeof source[key] === 'object' && source[key] !== null && !Array.isArray(source[key])) {
                        target[key] = utils.merge(target[key] || {}, source[key]);
                    } else {
                        target[key] = source[key];
                    }
                }
            }
            return target;
        },

        /**
         * Simple AJAX request
         */
        ajax: function(options) {
            var xhr = new XMLHttpRequest();
            xhr.open(options.method || 'GET', options.url, true);

            if (options.headers) {
                for (var header in options.headers) {
                    xhr.setRequestHeader(header, options.headers[header]);
                }
            }

            xhr.onreadystatechange = function() {
                if (xhr.readyState === 4) {
                    if (xhr.status >= 200 && xhr.status < 300) {
                        var response = xhr.responseText;
                        try {
                            response = JSON.parse(response);
                        } catch (e) {}
                        if (options.success) options.success(response);
                    } else {
                        if (options.error) options.error(xhr);
                    }
                }
            };

            xhr.send(options.data ? JSON.stringify(options.data) : null);
        },

        /**
         * Get query parameters from URL
         */
        getUrlParams: function() {
            var params = {};
            var search = window.location.search.substring(1);
            if (search) {
                var pairs = search.split('&');
                for (var i = 0; i < pairs.length; i++) {
                    var pair = pairs[i].split('=');
                    params[decodeURIComponent(pair[0])] = decodeURIComponent(pair[1] || '');
                }
            }
            return params;
        },

        /**
         * Get UTM parameters
         */
        getUtmParams: function() {
            var params = utils.getUrlParams();
            return {
                utmSource: params.utm_source || null,
                utmMedium: params.utm_medium || null,
                utmCampaign: params.utm_campaign || null,
                utmTerm: params.utm_term || null,
                utmContent: params.utm_content || null
            };
        },

        /**
         * Simple form validation
         */
        validateEmail: function(email) {
            var re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            return re.test(email);
        },

        /**
         * Sanitize input
         */
        sanitize: function(str) {
            if (!str) return '';
            var div = document.createElement('div');
            div.appendChild(document.createTextNode(str));
            return div.innerHTML;
        },

        /**
         * Log debug message
         */
        log: function() {
            if (CONFIG.debug && window.console && console.log) {
                console.log.apply(console, ['[Growlyt]'].concat(Array.prototype.slice.call(arguments)));
            }
        }
    };

    // Form renderer
    var renderer = {
        /**
         * Inject CSS styles
         */
        injectStyles: function() {
            if (CONFIG.cssLoaded) return;

            var css = [
                '.glf-form-container {',
                '  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;',
                '  max-width: 100%;',
                '  box-sizing: border-box;',
                '}',
                '.glf-form {',
                '  padding: 24px;',
                '  background: #ffffff;',
                '  border-radius: 12px;',
                '  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);',
                '}',
                '.glf-form-title {',
                '  font-size: 20px;',
                '  font-weight: 600;',
                '  color: #111827;',
                '  margin: 0 0 20px 0;',
                '}',
                '.glf-field {',
                '  margin-bottom: 16px;',
                '}',
                '.glf-label {',
                '  display: block;',
                '  font-size: 14px;',
                '  font-weight: 500;',
                '  color: #374151;',
                '  margin-bottom: 6px;',
                '}',
                '.glf-required {',
                '  color: #ef4444;',
                '  margin-left: 2px;',
                '}',
                '.glf-input, .glf-textarea, .glf-select {',
                '  width: 100%;',
                '  padding: 10px 14px;',
                '  font-size: 16px;',
                '  border: 1px solid #d1d5db;',
                '  border-radius: 8px;',
                '  background: #ffffff;',
                '  box-sizing: border-box;',
                '  transition: border-color 0.15s, box-shadow 0.15s;',
                '}',
                '.glf-input:focus, .glf-textarea:focus, .glf-select:focus {',
                '  outline: none;',
                '  border-color: #3b82f6;',
                '  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);',
                '}',
                '.glf-input.glf-error, .glf-textarea.glf-error {',
                '  border-color: #ef4444;',
                '}',
                '.glf-textarea {',
                '  min-height: 100px;',
                '  resize: vertical;',
                '}',
                '.glf-error-message {',
                '  font-size: 12px;',
                '  color: #ef4444;',
                '  margin-top: 4px;',
                '}',
                '.glf-checkbox-wrapper {',
                '  display: flex;',
                '  align-items: flex-start;',
                '  gap: 8px;',
                '}',
                '.glf-checkbox {',
                '  width: 18px;',
                '  height: 18px;',
                '  margin-top: 2px;',
                '}',
                '.glf-submit {',
                '  width: 100%;',
                '  padding: 12px 24px;',
                '  font-size: 16px;',
                '  font-weight: 600;',
                '  color: #ffffff;',
                '  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);',
                '  border: none;',
                '  border-radius: 8px;',
                '  cursor: pointer;',
                '  transition: transform 0.15s, box-shadow 0.15s;',
                '}',
                '.glf-submit:hover {',
                '  transform: translateY(-1px);',
                '  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);',
                '}',
                '.glf-submit:disabled {',
                '  opacity: 0.7;',
                '  cursor: not-allowed;',
                '  transform: none;',
                '}',
                '.glf-loading {',
                '  display: inline-block;',
                '  width: 16px;',
                '  height: 16px;',
                '  border: 2px solid #ffffff;',
                '  border-top-color: transparent;',
                '  border-radius: 50%;',
                '  animation: glf-spin 0.8s linear infinite;',
                '  margin-right: 8px;',
                '  vertical-align: middle;',
                '}',
                '@keyframes glf-spin {',
                '  to { transform: rotate(360deg); }',
                '}',
                '.glf-success {',
                '  text-align: center;',
                '  padding: 40px 24px;',
                '}',
                '.glf-success-icon {',
                '  width: 64px;',
                '  height: 64px;',
                '  background: linear-gradient(135deg, #10b981 0%, #059669 100%);',
                '  border-radius: 50%;',
                '  display: flex;',
                '  align-items: center;',
                '  justify-content: center;',
                '  margin: 0 auto 16px;',
                '}',
                '.glf-success-icon svg {',
                '  width: 32px;',
                '  height: 32px;',
                '  stroke: #ffffff;',
                '}',
                '.glf-success-title {',
                '  font-size: 20px;',
                '  font-weight: 600;',
                '  color: #111827;',
                '  margin: 0 0 8px 0;',
                '}',
                '.glf-success-message {',
                '  font-size: 16px;',
                '  color: #6b7280;',
                '  margin: 0;',
                '}',
                '.glf-privacy {',
                '  font-size: 12px;',
                '  color: #9ca3af;',
                '  text-align: center;',
                '  margin-top: 16px;',
                '}',
                '.glf-privacy a {',
                '  color: #6b7280;',
                '  text-decoration: underline;',
                '}'
            ].join('\n');

            var style = document.createElement('style');
            style.type = 'text/css';
            style.id = 'growlyt-embed-styles';
            if (style.styleSheet) {
                style.styleSheet.cssText = css;
            } else {
                style.appendChild(document.createTextNode(css));
            }
            document.head.appendChild(style);
            CONFIG.cssLoaded = true;
        },

        /**
         * Render form field
         */
        renderField: function(field) {
            var fieldId = 'glf-field-' + field.name;
            var required = field.required ? ' required' : '';
            var requiredMark = field.required ? '<span class="glf-required">*</span>' : '';

            var html = '<div class="glf-field">';

            if (field.type !== 'checkbox' && field.type !== 'hidden') {
                html += '<label class="glf-label" for="' + fieldId + '">' +
                        utils.sanitize(field.label) + requiredMark + '</label>';
            }

            switch (field.type) {
                case 'text':
                case 'email':
                case 'tel':
                case 'url':
                    html += '<input type="' + field.type + '" id="' + fieldId + '" name="' + field.name +
                            '" class="glf-input" placeholder="' + utils.sanitize(field.placeholder || '') +
                            '"' + required + '>';
                    break;

                case 'textarea':
                    html += '<textarea id="' + fieldId + '" name="' + field.name +
                            '" class="glf-textarea" placeholder="' + utils.sanitize(field.placeholder || '') +
                            '"' + required + '></textarea>';
                    break;

                case 'select':
                    html += '<select id="' + fieldId + '" name="' + field.name + '" class="glf-select"' + required + '>';
                    html += '<option value="">' + utils.sanitize(field.placeholder || 'Select...') + '</option>';
                    if (field.options) {
                        for (var i = 0; i < field.options.length; i++) {
                            var opt = field.options[i];
                            var value = typeof opt === 'object' ? opt.value : opt;
                            var label = typeof opt === 'object' ? opt.label : opt;
                            html += '<option value="' + utils.sanitize(value) + '">' + utils.sanitize(label) + '</option>';
                        }
                    }
                    html += '</select>';
                    break;

                case 'checkbox':
                    html += '<div class="glf-checkbox-wrapper">';
                    html += '<input type="checkbox" id="' + fieldId + '" name="' + field.name +
                            '" class="glf-checkbox"' + required + '>';
                    html += '<label for="' + fieldId + '">' + field.label + requiredMark + '</label>';
                    html += '</div>';
                    break;

                case 'hidden':
                    html += '<input type="hidden" name="' + field.name + '" value="' +
                            utils.sanitize(field.value || '') + '">';
                    break;
            }

            html += '<div class="glf-error-message" id="' + fieldId + '-error"></div>';
            html += '</div>';

            return html;
        },

        /**
         * Render complete form
         */
        renderForm: function(formConfig) {
            var html = '<div class="glf-form-container" id="glf-container-' + formConfig.id + '">';
            html += '<form class="glf-form" id="glf-form-' + formConfig.id + '" novalidate>';

            if (formConfig.title) {
                html += '<h3 class="glf-form-title">' + utils.sanitize(formConfig.title) + '</h3>';
            }

            if (formConfig.fields) {
                for (var i = 0; i < formConfig.fields.length; i++) {
                    html += renderer.renderField(formConfig.fields[i]);
                }
            }

            html += '<button type="submit" class="glf-submit">' +
                    utils.sanitize(formConfig.submitText || 'Submit') + '</button>';

            if (formConfig.showPrivacy !== false) {
                html += '<p class="glf-privacy">By submitting, you agree to our ' +
                        '<a href="' + (formConfig.privacyUrl || '#') + '" target="_blank">Privacy Policy</a></p>';
            }

            html += '</form></div>';

            return html;
        },

        /**
         * Render success state
         */
        renderSuccess: function(message) {
            return [
                '<div class="glf-success">',
                '  <div class="glf-success-icon">',
                '    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24">',
                '      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>',
                '    </svg>',
                '  </div>',
                '  <h3 class="glf-success-title">Thank you!</h3>',
                '  <p class="glf-success-message">' + utils.sanitize(message || 'Your submission has been received.') + '</p>',
                '</div>'
            ].join('\n');
        }
    };

    // Form handler
    var formHandler = {
        /**
         * Initialize form
         */
        init: function(container, formId, options) {
            options = options || {};

            utils.log('Initializing form:', formId);

            // Fetch form configuration
            utils.ajax({
                url: CONFIG.apiBaseUrl + '/api/v1/public/embed/forms/' + formId,
                method: 'GET',
                success: function(formConfig) {
                    formConfig.id = formId;
                    formConfig = utils.merge(formConfig, options);

                    // Apply custom styling
                    if (options.styling) {
                        formHandler.applyCustomStyles(formId, options.styling);
                    }

                    // Render form
                    container.innerHTML = renderer.renderForm(formConfig);

                    // Bind events
                    formHandler.bindEvents(container, formConfig);

                    // Track view
                    formHandler.trackView(formId);

                    // Store form state
                    state.forms[formId] = {
                        config: formConfig,
                        container: container,
                        submitted: false
                    };

                    utils.log('Form initialized:', formId);

                    // Trigger callback
                    if (options.onLoad) options.onLoad(formConfig);
                },
                error: function(xhr) {
                    utils.log('Failed to load form:', formId);
                    container.innerHTML = '<p style="color: #ef4444; text-align: center; padding: 20px;">Failed to load form. Please try again later.</p>';
                    if (options.onError) options.onError(xhr);
                }
            });
        },

        /**
         * Bind form events
         */
        bindEvents: function(container, formConfig) {
            var form = container.querySelector('#glf-form-' + formConfig.id);
            if (!form) return;

            form.addEventListener('submit', function(e) {
                e.preventDefault();
                formHandler.handleSubmit(formConfig);
            });

            // Real-time validation
            var inputs = form.querySelectorAll('input, textarea, select');
            for (var i = 0; i < inputs.length; i++) {
                inputs[i].addEventListener('blur', function() {
                    formHandler.validateField(this, formConfig);
                });
                inputs[i].addEventListener('input', function() {
                    var errorEl = document.getElementById(this.id + '-error');
                    if (errorEl) errorEl.textContent = '';
                    this.classList.remove('glf-error');
                });
            }
        },

        /**
         * Validate single field
         */
        validateField: function(field, formConfig) {
            var errorEl = document.getElementById(field.id + '-error');
            var valid = true;
            var message = '';

            if (field.required && !field.value.trim()) {
                valid = false;
                message = 'This field is required';
            } else if (field.type === 'email' && field.value && !utils.validateEmail(field.value)) {
                valid = false;
                message = 'Please enter a valid email address';
            }

            if (!valid) {
                field.classList.add('glf-error');
                if (errorEl) errorEl.textContent = message;
            } else {
                field.classList.remove('glf-error');
                if (errorEl) errorEl.textContent = '';
            }

            return valid;
        },

        /**
         * Validate entire form
         */
        validateForm: function(formConfig) {
            var form = document.getElementById('glf-form-' + formConfig.id);
            if (!form) return false;

            var inputs = form.querySelectorAll('input[required], textarea[required], select[required]');
            var valid = true;

            for (var i = 0; i < inputs.length; i++) {
                if (!formHandler.validateField(inputs[i], formConfig)) {
                    valid = false;
                }
            }

            return valid;
        },

        /**
         * Handle form submission
         */
        handleSubmit: function(formConfig) {
            if (!formHandler.validateForm(formConfig)) {
                return;
            }

            var form = document.getElementById('glf-form-' + formConfig.id);
            var submitBtn = form.querySelector('.glf-submit');
            var originalText = submitBtn.innerHTML;

            // Show loading state
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<span class="glf-loading"></span>Submitting...';

            // Collect form data
            var formData = new FormData(form);
            var data = {
                formData: {}
            };

            formData.forEach(function(value, key) {
                if (['email', 'firstName', 'lastName', 'phone', 'company'].indexOf(key) !== -1) {
                    data[key] = value;
                } else {
                    data.formData[key] = value;
                }
            });

            // Add tracking data
            var utmParams = utils.getUtmParams();
            data.sourceUrl = window.location.href;
            data.sourcePage = window.location.pathname;
            data.referrer = document.referrer;
            data.utmSource = utmParams.utmSource;
            data.utmMedium = utmParams.utmMedium;
            data.utmCampaign = utmParams.utmCampaign;

            // Submit
            utils.ajax({
                url: CONFIG.apiBaseUrl + '/api/v1/public/embed/forms/' + formConfig.id + '/submit',
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                data: data,
                success: function(response) {
                    utils.log('Form submitted successfully:', response);

                    // Show success state
                    var container = document.getElementById('glf-container-' + formConfig.id);
                    container.innerHTML = renderer.renderSuccess(response.message || formConfig.successMessage);

                    // Handle redirect
                    if (response.redirectUrl || formConfig.redirectUrl) {
                        setTimeout(function() {
                            window.location.href = response.redirectUrl || formConfig.redirectUrl;
                        }, 2000);
                    }

                    // Trigger callback
                    if (formConfig.onSuccess) formConfig.onSuccess(response);
                },
                error: function(xhr) {
                    utils.log('Form submission failed:', xhr);

                    // Reset button
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = originalText;

                    // Show error
                    var errorMsg = 'Something went wrong. Please try again.';
                    try {
                        var errResponse = JSON.parse(xhr.responseText);
                        errorMsg = errResponse.message || errorMsg;
                    } catch (e) {}

                    alert(errorMsg);

                    // Trigger callback
                    if (formConfig.onError) formConfig.onError(xhr);
                }
            });
        },

        /**
         * Track form view
         */
        trackView: function(formId) {
            utils.ajax({
                url: CONFIG.apiBaseUrl + '/api/v1/public/embed/forms/' + formId + '/view',
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                data: {
                    url: window.location.href,
                    referrer: document.referrer
                }
            });
        },

        /**
         * Apply custom styles
         */
        applyCustomStyles: function(formId, styling) {
            var styleId = 'glf-custom-' + formId;
            var existingStyle = document.getElementById(styleId);
            if (existingStyle) existingStyle.remove();

            var css = '#glf-container-' + formId + ' {';

            if (styling.primaryColor) {
                css += '--glf-primary: ' + styling.primaryColor + ';';
            }
            if (styling.backgroundColor) {
                css += 'background-color: ' + styling.backgroundColor + ';';
            }
            if (styling.borderRadius) {
                css += 'border-radius: ' + styling.borderRadius + ';';
            }
            if (styling.fontFamily) {
                css += 'font-family: ' + styling.fontFamily + ';';
            }

            css += '}';

            if (styling.primaryColor) {
                css += '#glf-container-' + formId + ' .glf-submit {';
                css += 'background: linear-gradient(135deg, ' + styling.primaryColor + ' 0%, ' + styling.primaryColor + ' 100%);';
                css += '}';
                css += '#glf-container-' + formId + ' .glf-input:focus, ';
                css += '#glf-container-' + formId + ' .glf-textarea:focus {';
                css += 'border-color: ' + styling.primaryColor + ';';
                css += 'box-shadow: 0 0 0 3px ' + styling.primaryColor + '1a;';
                css += '}';
            }

            var style = document.createElement('style');
            style.type = 'text/css';
            style.id = styleId;
            style.appendChild(document.createTextNode(css));
            document.head.appendChild(style);
        }
    };

    // Main API
    var GrowlytForm = function() {
        var args = Array.prototype.slice.call(arguments);

        if (!state.initialized) {
            state.queue.push(args);
            return;
        }

        var command = args[0];

        switch (command) {
            case 'init':
                var formId = args[1];
                var options = args[2] || {};
                var containerId = options.containerId || 'growlyt-form-' + formId;
                var container = document.getElementById(containerId);

                if (container) {
                    formHandler.init(container, formId, options);
                } else {
                    utils.log('Container not found:', containerId);
                }
                break;

            case 'setConfig':
                utils.merge(CONFIG, args[1]);
                break;

            case 'debug':
                CONFIG.debug = args[1] !== false;
                break;

            default:
                utils.log('Unknown command:', command);
        }
    };

    // Auto-initialize on DOM ready
    function initialize() {
        if (state.initialized) return;

        utils.log('Growlyt Embed v' + CONFIG.version + ' initializing');

        // Inject styles
        renderer.injectStyles();

        // Process queue
        state.initialized = true;

        for (var i = 0; i < state.queue.length; i++) {
            GrowlytForm.apply(null, state.queue[i]);
        }
        state.queue = [];

        // Auto-detect and initialize forms
        var formContainers = document.querySelectorAll('[data-form-id]');
        for (var i = 0; i < formContainers.length; i++) {
            var container = formContainers[i];
            var formId = container.getAttribute('data-form-id');
            var options = {};

            // Parse data attributes
            if (container.getAttribute('data-styling')) {
                try {
                    options.styling = JSON.parse(container.getAttribute('data-styling'));
                } catch (e) {}
            }

            formHandler.init(container, formId, options);
        }

        utils.log('Initialization complete');
    }

    // Initialize when DOM is ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initialize);
    } else {
        initialize();
    }

    // Expose API
    window.GrowlytForm = GrowlytForm;
    window.glf = GrowlytForm;

})(window, document);
