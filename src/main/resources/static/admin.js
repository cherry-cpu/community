(function () {
  'use strict';
  var storage = window.localStorage;
  var isFileOrigin = window.location.protocol === 'file:';
  var contextPath = isFileOrigin
    ? 'http://localhost:7088/concession-service'
    : window.location.pathname.substring(0, window.location.pathname.lastIndexOf('/'));
  var apiBase = contextPath + '/api';
  function pageUrl(file) {
    return isFileOrigin ? file : contextPath + '/' + file;
  }
  function authHeaders() {
    return {
      'Content-Type': 'application/json',
      'Authorization': 'Bearer ' + storage.getItem('accessToken'),
      'X-Tenant-Id': storage.getItem('tenantId')
    };
  }
  async function request(path, options) {
    var response = await fetch(apiBase + path, Object.assign({ headers: authHeaders() }, options || {}));
    var body = response.status === 204 ? null : await response.json();
    if (!response.ok) throw new Error((body && body.message) || 'Request failed');
    return body;
  }
  function redirectIfUnauthenticated() {
    if (!storage.getItem('accessToken') && !window.location.pathname.endsWith('admin-login.html')) {
      window.location.href = pageUrl('admin-login.html');
    }
  }

  var login = document.getElementById('login-form');
  if (login) {
    var communitiesByKey = {};
    var communityInput = document.getElementById('community-name');
    var communityList = document.getElementById('community-options');
    fetch(apiBase + '/communities')
      .then(function (r) { return r.ok ? r.json() : []; })
      .then(function (items) {
        if (!Array.isArray(items)) return;
        items.forEach(function (c) {
          if (c.name) communitiesByKey[c.name.toLowerCase()] = c;
          if (c.code) communitiesByKey[c.code.toLowerCase()] = c;
          if (c.id) communitiesByKey[c.id.toLowerCase()] = c;
          if (communityList) {
            var opt = document.createElement('option');
            opt.value = c.name;
            communityList.appendChild(opt);
          }
        });
        if (communityInput && !communityInput.value && items.length) {
          communityInput.value = items[0].name;
        }
      })
      .catch(function () {});

    login.addEventListener('submit', async function (event) {
      event.preventDefault();
      var error = document.getElementById('login-error');
      error.textContent = '';
      try {
        var communityEntered = communityInput.value.trim();
        var matched = communitiesByKey[communityEntered.toLowerCase()];
        var tenantHeader = matched ? matched.id : communityEntered;
        var identifier = document.getElementById('email').value.trim();
        var token = await fetch(apiBase + '/auth/login', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json', 'X-Tenant-Id': tenantHeader },
          body: JSON.stringify({ identifier: identifier, password: document.getElementById('password').value })
        });
        var data = await token.json();
        if (!token.ok) throw new Error(data.message || 'Sign-in failed');
        storage.setItem('accessToken', data.accessToken);
        storage.setItem('refreshToken', data.refreshToken || '');
        storage.setItem('tenantId', data.tenantId || tenantHeader);
        storage.setItem('communityName', data.communityName || (matched ? matched.name : communityEntered));
        storage.setItem('userRole', data.role || '');
        window.location.href = pageUrl('admin.html');
      } catch (e) { error.textContent = e.message; }
    });
    return;
  }

  redirectIfUnauthenticated();
  var logout = document.getElementById('logout');
  if (logout) logout.addEventListener('click', function () { storage.clear(); window.location.href = pageUrl('admin-login.html'); });
  var today = new Date(), monthStart = new Date(today.getFullYear(), today.getMonth(), 1);
  function iso(date) { return date.toISOString().slice(0, 10); }
  document.getElementById('from').value = iso(monthStart);
  document.getElementById('to').value = iso(today);

  function money(value) { return new Intl.NumberFormat(undefined, { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(Number(value || 0)); }
  function escapeHtml(value) { return String(value).replace(/[&<>"']/g, function (char) { return ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char]; }); }

  async function loadPeople() {
    var container = document.getElementById('people-list');
    if (!container) return;
    try {
      var users = await request('/admin/users');
      if (!users.length) {
        container.innerHTML = '<p class="muted">No people found in this community.</p>';
        return;
      }
      container.innerHTML = users.map(function (u) {
        return '<div class="reward"><div><strong>' + escapeHtml(u.fullName) + ' (' + escapeHtml(u.role) + ')</strong>' +
          '<small>' + escapeHtml(u.email) + ' • ' + escapeHtml(u.phoneNumber || '') + (u.villaNumber ? ' • House ' + escapeHtml(u.villaNumber) : '') + '</small></div>' +
          '<div style="display:flex;gap:8px;align-items:center;">' +
          '<button class="button secondary" type="button" data-edit-user="' + escapeHtml(u.id) + '">Edit</button>' +
          '<button class="button ghost" type="button" data-toggle-user="' + escapeHtml(u.id) + '" data-enabled="' + Boolean(u.enabled) + '">' + (u.enabled ? 'Disable' : 'Enable') + '</button>' +
          '</div></div>';
      }).join('');
      container.querySelectorAll('[data-edit-user]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          var target = users.find(function (u) { return u.id === btn.getAttribute('data-edit-user'); });
          if (!target) return;
          document.getElementById('person-id').value = target.id;
          document.getElementById('person-name').value = target.fullName || '';
          document.getElementById('person-email').value = target.email || '';
          document.getElementById('person-phone').value = target.phoneNumber || '';
          document.getElementById('person-villa').value = target.villaNumber || '';
          document.getElementById('person-role').value = target.role || 'RESIDENT';
          document.getElementById('person-password').value = '';
          document.getElementById('person-submit').textContent = 'Save changes';
          document.getElementById('person-cancel').style.display = 'inline-block';
        });
      });
      container.querySelectorAll('[data-toggle-user]').forEach(function (btn) {
        btn.addEventListener('click', async function () {
          var id = btn.getAttribute('data-toggle-user');
          var isEnabled = btn.getAttribute('data-enabled') === 'true';
          try {
            await request('/admin/users/' + encodeURIComponent(id) + (isEnabled ? '/disable' : '/enable'), { method: 'PUT' });
            loadPeople();
          } catch (e) {
            document.getElementById('person-msg').textContent = e.message;
          }
        });
      });
    } catch (e) {
      container.innerHTML = '<p class="error">' + escapeHtml(e.message) + '</p>';
    }
  }

  async function loadSuperAdmin() {
    var panel = document.getElementById('super-admin-panel');
    if (!panel || storage.getItem('userRole') !== 'SUPER_ADMIN') return;
    panel.style.display = 'block';
    var filter = document.getElementById('community-filter');
    var selected = filter.value;
    var overview = await request('/super-admin/overview' + (selected ? '?communityId=' + encodeURIComponent(selected) : ''));
    if (filter.options.length <= 1 && Array.isArray(overview.communities)) {
      overview.communities.forEach(function (c) {
        var opt = document.createElement('option');
        opt.value = c.id;
        opt.textContent = c.name + ' (' + c.code + ')';
        filter.appendChild(opt);
      });
    }
    document.getElementById('super-communities').innerHTML = (overview.communities || []).map(function (c) {
      return '<div class="reward"><div><strong>' + escapeHtml(c.name) + ' (' + escapeHtml(c.code) + ')</strong>' +
        '<small>Users: ' + c.userCount + ' • Villas: ' + c.villaCount + ' • Open complaints: ' + c.openComplaints + ' • Dues: ' + money(c.totalDues) + '</small></div>' +
        '<span>' + (c.active ? 'Active' : 'Disabled') + '</span></div>';
    }).join('');
    document.getElementById('super-details').innerHTML =
      '<p class="muted">Filtered accounts: ' + (overview.users || []).length +
      ' • Bills: ' + (overview.bills || []).length +
      ' • Complaints: ' + (overview.complaints || []).length +
      ' • Bulk buys: ' + (overview.bulkPurchases || []).length + '</p>';
  }

  var personForm = document.getElementById('person-form');
  if (personForm) {
    var cancelBtn = document.getElementById('person-cancel');
    function resetPersonForm() {
      personForm.reset();
      document.getElementById('person-id').value = '';
      document.getElementById('person-submit').textContent = 'Add person';
      cancelBtn.style.display = 'none';
    }
    cancelBtn.addEventListener('click', resetPersonForm);
    personForm.addEventListener('submit', async function (event) {
      event.preventDefault();
      var msg = document.getElementById('person-msg');
      msg.textContent = '';
      var id = document.getElementById('person-id').value;
      var password = document.getElementById('person-password').value;
      if (!id && password.length < 6) {
        msg.textContent = 'Password must be at least 6 characters.';
        return;
      }
      try {
        var payload = {
          fullName: document.getElementById('person-name').value.trim(),
          email: document.getElementById('person-email').value.trim(),
          phoneNumber: document.getElementById('person-phone').value.trim(),
          villaNumber: document.getElementById('person-villa').value.trim(),
          role: document.getElementById('person-role').value
        };
        if (password) payload.password = password;
        await request(id ? '/admin/users/' + encodeURIComponent(id) : '/admin/users', {
          method: id ? 'PUT' : 'POST',
          body: JSON.stringify(payload)
        });
        resetPersonForm();
        msg.textContent = id ? 'Updated.' : 'Created.';
        loadPeople();
      } catch (e) {
        msg.textContent = e.message;
      }
    });
  }

  var filterSelect = document.getElementById('community-filter');
  if (filterSelect) filterSelect.addEventListener('change', loadSuperAdmin);

  async function load() {
    var error = document.getElementById('dashboard-error'); error.textContent = '';
    try {
      var from = document.getElementById('from').value, to = document.getElementById('to').value;
      var report = await request('/reports/financial?from=' + encodeURIComponent(from) + '&to=' + encodeURIComponent(to));
      document.getElementById('income').textContent = money(report.income);
      document.getElementById('collections').textContent = money(report.collections);
      document.getElementById('dues').textContent = money(report.dues);
      document.getElementById('savings').textContent = money(report.bulkPurchaseSavings);
      document.getElementById('event-spending').textContent = money(report.eventSpending);
      document.getElementById('expenses').textContent = money(report.expenses);
      var rewards = await request('/rewards/catalog');
      document.getElementById('rewards').innerHTML = rewards.length ? rewards.map(function (item) { return '<div class="reward"><div><strong>' + escapeHtml(item.name) + '</strong><small>' + item.pointsCost + ' points</small></div><span>' + (item.active ? 'Active' : 'Inactive') + '</span></div>'; }).join('') : '<p class="muted">No active rewards.</p>';
      document.getElementById('tenant-label').textContent = (storage.getItem('communityName') || storage.getItem('tenantId')) + (storage.getItem('userRole') ? ' (' + storage.getItem('userRole') + ')' : '');
      await loadPeople();
      await loadSuperAdmin();
    } catch (e) { error.textContent = e.message; }
  }
  var refresh = document.getElementById('refresh'), report = document.getElementById('load-report');
  if (refresh) refresh.addEventListener('click', load);
  if (report) report.addEventListener('click', load);
  if (document.getElementById('income')) load();
}());
