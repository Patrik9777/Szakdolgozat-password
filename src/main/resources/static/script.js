const API_BASE = '/api';

const COMMON_PASSWORDS_FALLBACK = [
    'password', '123456', '12345678', 'qwerty', 'abc123', 'monkey', '1234567',
    'letmein', 'trustno1', 'dragon', 'baseball', '111111', 'iloveyou', 'master',
    'sunshine', 'ashley', 'bailey', 'passw0rd', 'shadow', '123123', '654321',
    'superman', 'qazwsx', 'michael', 'football'
];

let bruteForceRunning = false;
let bruteForceSimulation = null;
let currentLanguage = 'hu';
let lastBruteForce = null;
let recaptchaToken = null;
let captchaEnabled = false;
let bfLoginRunning = false;
let bfSessionId = null;
let bfInterval = null;

const CHECK_MARK = 'tartalmaz';
const CROSS_MARK = 'nem tartalmaz';

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    initializeEventListeners();
    loadSecurityTips();
    loadCommonPasswords();
    loadCaptchaStatus();
    loadLoginInfo();
});

function safeOn(id, eventName, handler) {
    const el = document.getElementById(id);
    if (el) {
        el.addEventListener(eventName, handler);
    }
}

function initializeEventListeners() {
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            switchTab(e.target.dataset.tab, e.target);
        });
    });

    safeOn('password-input', 'input', analyzePassword);
    safeOn('toggle-password', 'click', togglePasswordVisibility);

    safeOn('gen-length', 'input', (e) => {
        const display = document.getElementById('length-display');
        if (display) display.textContent = e.target.value;
    });
    safeOn('gen-generate', 'click', generatePassword);
    safeOn('gen-copy', 'click', copyGeneratedPassword);

    safeOn('bf-start', 'click', startBruteForceSimulation);
    safeOn('bf-pause', 'click', pauseBruteForceSimulation);
    safeOn('bf-reset', 'click', resetBruteForceSimulation);

    safeOn('login-submit', 'click', loginSimulate);
    safeOn('bf-login-start', 'click', startLoginBruteForce);
    safeOn('bf-login-stop', 'click', stopLoginBruteForce);
    safeOn('bf-login-reset', 'click', resetLoginBruteForce);

    safeOn('bf-speed-input', 'input', (e) => {
        const raw = parseInt(e.target.value || '1', 10);
        const value = Math.min(100, Math.max(1, isNaN(raw) ? 1 : raw));
        e.target.value = value;
    });
}

function switchTab(tabName, button) {
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });

    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.remove('active');
    });

    document.getElementById(tabName).classList.add('active');

    if (button) {
        button.classList.add('active');
    }
}

async function loadCaptchaStatus() {
    try {
        const response = await fetch(`${API_BASE}/captcha/status`);
        const data = await response.json();
        captchaEnabled = !!data.enabled;

        const captchaSection = document.getElementById('login-captcha-section');
        const captchaContainer = document.getElementById('login-captcha-container');
        const messageEl = document.getElementById('captcha-message');

        if (!captchaEnabled) {
            if (captchaSection) captchaSection.classList.add('hidden');
            if (captchaContainer) captchaContainer.classList.add('hidden');
            messageEl.textContent = 'CAPTCHA kikapcsolva (fejlesztői mód).';
            messageEl.className = 'message';
            recaptchaToken = 'disabled';
            return;
        }

        if (captchaSection) captchaSection.classList.remove('hidden');
        if (captchaContainer) captchaContainer.classList.remove('hidden');
        recaptchaToken = null;

        if (!document.getElementById('recaptcha-script')) {
            const script = document.createElement('script');
            script.id = 'recaptcha-script';
            script.src = 'https://www.google.com/recaptcha/api.js';
            script.async = true;
            script.defer = true;
            document.head.appendChild(script);
        }
    } catch (error) {
        console.error('CAPTCHA státusz hiba:', error);
    }
}

function recaptchaCallback(token) {
    recaptchaToken = token;
    const messageEl = document.getElementById('captcha-message');
    messageEl.textContent = 'CAPTCHA ellenőrzés sikeres.';
    messageEl.className = 'message success';
}

function recaptchaExpiredCallback() {
    recaptchaToken = null;
    const messageEl = document.getElementById('captcha-message');
    messageEl.textContent = 'A CAPTCHA lejárt, kérlek próbáld újra.';
    messageEl.className = 'message error';
}

function recaptchaErrorCallback() {
    recaptchaToken = null;
    const messageEl = document.getElementById('captcha-message');
    messageEl.textContent = 'CAPTCHA hiba történt, kérlek frissítsd az oldalt.';
    messageEl.className = 'message error';
}

async function analyzePassword() {
    const password = document.getElementById('password-input').value;
    const resultsDiv = document.getElementById('analysis-results');

    if (!password) {
        resultsDiv.classList.add('hidden');
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/analyze`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ password })
        });
        const data = await response.json();

        if (!response.ok) {
            resultsDiv.classList.add('hidden');
            return;
        }

        lastBruteForce = data.bruteForce || null;

        if (data.details && data.details.isCommonPassword) {
            data.score = 0;
            data.strength = 'GYENGE';
            data.color = '#FF4444';
        }

        document.getElementById('score-value').textContent = `${data.score}/100`;
        const progressFill = document.getElementById('progress-fill');
        progressFill.style.width = data.score + '%';
        progressFill.style.backgroundColor = data.color;

        document.getElementById('strength-text').textContent = data.strength;
        const badge = document.getElementById('strength-color');
        badge.textContent = data.strength;
        badge.style.backgroundColor = data.color;

        document.getElementById('detail-length').textContent = data.details.length;
        document.getElementById('detail-uppercase').textContent = data.details.hasUppercase ? CHECK_MARK : CROSS_MARK;
        document.getElementById('detail-lowercase').textContent = data.details.hasLowercase ? CHECK_MARK : CROSS_MARK;
        document.getElementById('detail-digits').textContent = data.details.hasDigits ? CHECK_MARK : CROSS_MARK;
        document.getElementById('detail-special').textContent = data.details.hasSpecialChars ? CHECK_MARK : CROSS_MARK;
        document.getElementById('detail-common').textContent = data.details.isCommonPassword ? CROSS_MARK : CHECK_MARK;
        document.getElementById('detail-repeating').textContent = data.details.hasRepeatingChars ? CROSS_MARK : CHECK_MARK;
        document.getElementById('detail-sequential').textContent = data.details.hasSequentialChars ? CROSS_MARK : CHECK_MARK;

        document.getElementById('bf-total').textContent = formatNumber(data.bruteForce.totalCombinations);
        document.getElementById('bf-attempts').textContent = formatNumber(data.bruteForce.averageAttempts);
        document.getElementById('bf-time').textContent = data.bruteForce.formattedTime;

        document.getElementById('brute-force-animation').classList.remove('hidden');
        resetBruteForceSimulation();

        resultsDiv.classList.remove('hidden');
    } catch (error) {
        console.error('Elemzési hiba:', error);
    }
}

function togglePasswordVisibility() {
    const input = document.getElementById('password-input');
    const btn = document.getElementById('toggle-password');

    if (input.type === 'password') {
        input.type = 'text';
        btn.textContent = '👁';
    } else {
        input.type = 'password';
        btn.textContent = '👁';
    }
}

async function generatePassword() {
    const length = parseInt(document.getElementById('gen-length').value);
    const includeLower = document.getElementById('gen-lowercase').checked;
    const includeUpper = document.getElementById('gen-uppercase').checked;
    const includeDigits = document.getElementById('gen-digits').checked;
    const includeSpecial = document.getElementById('gen-special').checked;

    try {
        const response = await fetch(`${API_BASE}/generate-password`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                length,
                includeLower,
                includeUpper,
                includeDigits,
                includeSpecial
            })
        });
        const data = await response.json();

        document.getElementById('gen-password-output').value = data.password;
        document.getElementById('generated-password').classList.remove('hidden');
        document.getElementById('gen-message').textContent = '';
    } catch (error) {
        console.error('Generálási hiba:', error);
    }
}

async function copyGeneratedPassword() {
    const passwordField = document.getElementById('gen-password-output');
    const messageEl = document.getElementById('gen-message');

    try {
        if (navigator.clipboard && window.isSecureContext) {
            await navigator.clipboard.writeText(passwordField.value);
        } else {
            passwordField.select();
            document.execCommand('copy');
        }
        messageEl.textContent = 'Jelszó másolva.';
        messageEl.className = 'message success';
    } catch (error) {
        messageEl.textContent = 'Másolás sikertelen.';
        messageEl.className = 'message error';
    }

    setTimeout(() => {
        messageEl.textContent = '';
    }, 2000);
}

function startBruteForceSimulation() {
    const password = document.getElementById('password-input').value;
    if (!password || !lastBruteForce) return;

    bruteForceRunning = true;
    document.getElementById('bf-start').classList.add('hidden');
    document.getElementById('bf-pause').classList.remove('hidden');
    document.getElementById('bf-reset').classList.remove('hidden');

    const attemptsPerSecond = Number(lastBruteForce.attemptsPerSecond || 100_000_000);
    const rawAttempts = Number(lastBruteForce.averageAttempts || 0);
    const totalAttempts = Math.min(Number.MAX_SAFE_INTEGER, rawAttempts);
    const totalTime = totalAttempts / attemptsPerSecond;

    const startTime = Date.now();
    const attemptsList = [];
    const charset = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*';

    const animationInterval = setInterval(() => {
        if (!bruteForceRunning) {
            clearInterval(animationInterval);
            return;
        }

        const elapsedTime = (Date.now() - startTime) / 1000;
        const progress = Math.min((elapsedTime / totalTime) * 100, 100);
        const currentAttempt = Math.floor((progress / 100) * totalAttempts);

        attemptsList.length = 0;
        for (let i = 0; i < 15; i++) {
            let attempt = '';
            for (let j = 0; j < password.length; j++) {
                attempt += charset.charAt(Math.floor(Math.random() * charset.length));
            }
            attemptsList.push(attempt);
        }

        document.getElementById('bf-progress-fill').style.width = progress + '%';
        document.getElementById('bf-percentage').textContent = Math.floor(progress) + '%';
        document.getElementById('bf-attempts-current').textContent =
            `${formatNumber(currentAttempt)} / ${formatNumber(totalAttempts)}`;

        document.getElementById('bf-speed').textContent =
            `${formatNumber(attemptsPerSecond)} próbálkozás/sec (átlagos CPU)`;

        const remainingTime = totalTime - elapsedTime;
        document.getElementById('bf-eta').textContent =
            `ETA: ${formatTime(Math.max(0, remainingTime))}`;

        document.getElementById('bf-attempts-display').innerHTML = attemptsList
            .map(attempt => `<span class="attempt-badge">${attempt}</span>`)
            .join('');

        if (progress >= 100) {
            clearInterval(animationInterval);
            bruteForceRunning = false;

            const attemptsDisplay = document.getElementById('bf-attempts-display');
            attemptsDisplay.innerHTML = `
                <div style="text-align: center; padding: 20px; background: rgba(22, 163, 74, 0.1); border-radius: 8px; margin-top: 10px;">
                    <h3 style="color: #16a34a; margin-bottom: 10px;">JELSZÓ MEGFEJTVE!</h3>
                    <p style="font-size: 1.2em; font-weight: bold; color: #1e293b; word-break: break-all;">
                        ${password}
                    </p>
                    <p style="color: #64748b; margin-top: 10px; font-size: 0.9em;">
                        Szükséges próbálkozások: ${formatNumber(totalAttempts)}<br>
                        Szükséges idő: ${formatTime(totalTime)}<br>
                        Processzor: ${formatNumber(attemptsPerSecond)} próbálkozás/másodperc (átlagos CPU)
                    </p>
                </div>
            `;

            document.getElementById('bf-start').classList.remove('hidden');
            document.getElementById('bf-pause').classList.add('hidden');
        }
    }, 100);
}

function pauseBruteForceSimulation() {
    bruteForceRunning = false;
    document.getElementById('bf-pause').classList.add('hidden');
    document.getElementById('bf-start').classList.remove('hidden');
}

function resetBruteForceSimulation() {
    bruteForceRunning = false;
    document.getElementById('bf-progress-fill').style.width = '0%';
    document.getElementById('bf-percentage').textContent = '0%';
    document.getElementById('bf-attempts-current').textContent = '0 / 0';
    document.getElementById('bf-speed').textContent = '0 próbálkozás/sec';
    document.getElementById('bf-eta').textContent = 'ETA: --';
    document.getElementById('bf-attempts-display').innerHTML = '';
}

async function loadLoginInfo() {
    try {
        const response = await fetch(`${API_BASE}/login-info`);
        const data = await response.json();
        document.getElementById('login-username').value = data.username || 'demo';
        document.getElementById('login-pass-length').textContent = data.passwordLength || 4;
        document.getElementById('login-charset-hint').textContent = data.charsetHint || 'kisbetűk + számok';
    } catch (error) {
        console.error('Login info hiba:', error);
    }
}

async function loginSimulate() {
    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;
    const messageEl = document.getElementById('login-message');

    if (!username || !password) {
        messageEl.textContent = 'Adj meg felhasználónevet és jelszót.';
        messageEl.className = 'message error';
        return;
    }

    if (captchaEnabled && !recaptchaToken) {
        messageEl.textContent = 'CAPTCHA szükséges a belépéshez.';
        messageEl.className = 'message error';
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/login-simulate`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password, captchaToken: recaptchaToken })
        });
        const data = await response.json();

        if (!response.ok) {
            messageEl.textContent = data.error || 'Belépés sikertelen.';
            messageEl.className = 'message error';
            return;
        }

        if (data.success) {
            messageEl.textContent = 'Sikeres belépés.';
            messageEl.className = 'message success';
        } else {
            messageEl.textContent = 'Sikertelen belépés.';
            messageEl.className = 'message error';
        }
    } catch (error) {
        console.error('Login hiba:', error);
    }
}

function resetLoginBruteForce() {
    stopLoginBruteForce();
    document.getElementById('bf-login-status').textContent = 'Várakozik';
    document.getElementById('bf-login-attempts').textContent = '0';
    document.getElementById('bf-login-last').textContent = '-';
}

function stopLoginBruteForce() {
    bfLoginRunning = false;
    if (bfInterval) {
        clearInterval(bfInterval);
        bfInterval = null;
    }
    document.getElementById('bf-login-start').classList.remove('hidden');
    document.getElementById('bf-login-stop').classList.add('hidden');
}

async function startLoginBruteForce() {
    if (bfLoginRunning) return;

    const username = document.getElementById('login-username').value || 'demo';
    const charset = document.getElementById('bf-charset').value;
    const maxLength = parseInt(document.getElementById('bf-max-length').value, 10) || 4;
    const speed = Math.min(100, Math.max(1, parseInt(document.getElementById('bf-speed-input').value, 10) || 10));

    if (!charset || charset.length === 0) {
        document.getElementById('bf-login-status').textContent = 'Adj meg karakterkészletet.';
        return;
    }

    if (captchaEnabled && !recaptchaToken) {
        document.getElementById('bf-login-status').textContent = 'CAPTCHA szükséges a támadás indításához.';
        return;
    }

    try {
        const startResp = await fetch(`${API_BASE}/bruteforce/start`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ captchaToken: recaptchaToken })
        });
        const startData = await startResp.json();
        if (!startResp.ok) {
            document.getElementById('bf-login-status').textContent = startData.error || 'CAPTCHA szükséges.';
            return;
        }
        bfSessionId = startData.sessionId;
    } catch (error) {
        document.getElementById('bf-login-status').textContent = 'Nem sikerült elindítani.';
        return;
    }

    let commonQueue = [];
    try {
        const commonResp = await fetch(`${API_BASE}/common-passwords`);
        const commonData = await commonResp.json();
        if (commonResp.ok && Array.isArray(commonData.passwords) && commonData.passwords.length > 0) {
            commonQueue = commonData.passwords.slice();
        }
    } catch (error) {
        commonQueue = [];
    }

    if (commonQueue.length === 0) {
        commonQueue = COMMON_PASSWORDS_FALLBACK.slice();
    }

    const tried = new Set(commonQueue);

    bfLoginRunning = true;
    document.getElementById('bf-login-start').classList.add('hidden');
    document.getElementById('bf-login-stop').classList.remove('hidden');
    document.getElementById('bf-login-status').textContent = 'Fut... (gyakori jelszavakkal kezd)';

    let attempts = 0;
    let current = Array(1).fill(0);

    const nextBruteGuess = () => {
        let guess = '';
        for (let i = 0; i < current.length; i++) {
            guess += charset[current[i]];
        }
        let idx = current.length - 1;
        while (idx >= 0) {
            current[idx] += 1;
            if (current[idx] < charset.length) break;
            current[idx] = 0;
            idx -= 1;
        }
        if (idx < 0) {
            if (current.length < maxLength) {
                current = Array(current.length + 1).fill(0);
            } else {
                return null;
            }
        }
        return guess;
    };

    const nextGuess = () => {
        if (commonQueue.length > 0) {
            return commonQueue.shift();
        }
        let guess = nextBruteGuess();
        while (guess !== null && tried.has(guess)) {
            guess = nextBruteGuess();
        }
        if (guess !== null) {
            tried.add(guess);
        }
        return guess;
    };

    bfInterval = setInterval(async () => {
        if (!bfLoginRunning) return;

        const guess = nextGuess();
        if (guess === null) {
            document.getElementById('bf-login-status').textContent = 'Elfogyott a kombináció.';
            stopLoginBruteForce();
            return;
        }

        attempts += 1;
        document.getElementById('bf-login-attempts').textContent = attempts.toString();
        document.getElementById('bf-login-last').textContent = guess;

        try {
            const resp = await fetch(`${API_BASE}/bruteforce/attempt`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ sessionId: bfSessionId, username, password: guess })
            });
            const data = await resp.json();
            if (!resp.ok) {
                document.getElementById('bf-login-status').textContent = data.error || 'Hiba';
                stopLoginBruteForce();
                return;
            }
            if (data.success) {
                document.getElementById('bf-login-status').textContent = `Siker! Jelszó: ${guess}`;
                stopLoginBruteForce();
                return;
            }
        } catch (error) {
            document.getElementById('bf-login-status').textContent = 'Hálózati hiba.';
            stopLoginBruteForce();
        }
    }, Math.max(10, Math.floor(1000 / speed)));
}

async function loadSecurityTips() {
    try {
        const response = await fetch(`${API_BASE}/security-tips`);
        const data = await response.json();

        const container = document.getElementById('tips-container');
        container.innerHTML = data.tips.map(tip => `
            <div class="tip-card">
                <h4>${tip.title}</h4>
                <p>${tip.description}</p>
            </div>
        `).join('');
    } catch (error) {
        console.error('Tippek betöltési hiba:', error);
    }
}

async function loadCommonPasswords() {
    try {
        const response = await fetch(`${API_BASE}/common-passwords`);
        const data = await response.json();

        const container = document.getElementById('common-passwords-container');
        container.innerHTML = data.passwords.map(pwd => `
            <div class="password-badge">${pwd}</div>
        `).join('');
    } catch (error) {
        console.error('Gyakori jelszavak betöltési hiba:', error);
    }
}

function formatNumber(num) {
    if (num >= 1_000_000_000) {
        return (num / 1_000_000_000).toFixed(2) + 'B';
    } else if (num >= 1_000_000) {
        return (num / 1_000_000).toFixed(2) + 'M';
    } else if (num >= 1_000) {
        return (num / 1_000).toFixed(2) + 'K';
    }
    return num.toString();
}

function formatTime(seconds) {
    if (seconds < 60) return Math.floor(seconds) + 's';
    if (seconds < 3600) return Math.floor(seconds / 60) + 'm ' + Math.floor(seconds % 60) + 's';
    if (seconds < 86400) return Math.floor(seconds / 3600) + 'h ' + Math.floor((seconds % 3600) / 60) + 'm';
    return Math.floor(seconds / 86400) + 'd';
}