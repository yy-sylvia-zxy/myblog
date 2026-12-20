<template>
  <div class="app-shell">
    <header class="app-nav">
      <RouterLink class="app-brand" to="/">MyBlog</RouterLink>
      <nav>
        <RouterLink to="/">文章列表</RouterLink>
        <RouterLink to="/journey">岁月足迹</RouterLink>
        <RouterLink class="nav-write" to="/new">发表文章</RouterLink>
      </nav>
    </header>
    <main>
      <RouterView />
    </main>
  </div>
</template>

<style>
:root {
  font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
  color: #1f2937;
  background: #f9fafb;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
}

.app-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 24px;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
}

.app-brand {
  font-size: 20px;
  font-weight: 700;
  color: #16a34a;
  text-decoration: none;
}

.app-nav nav {
  display: flex;
  gap: 16px;
  align-items: center;
}

.app-nav a {
  color: #374151;
  text-decoration: none;
  font-size: 14px;
}

.app-nav a.router-link-active {
  color: #16a34a;
  font-weight: 600;
}

.nav-write {
  padding: 7px 14px;
  border-radius: 8px;
  background: #16a34a;
  color: #ffffff !important;
}

.form-page {
  max-width: 760px;
  margin: 32px auto;
  padding: 24px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 14px;
}

.form-page h1 {
  margin-top: 0;
  color: #111827;
}

.form-group {
  display: block;
  margin-bottom: 18px;
}

.form-group span {
  display: block;
  margin-bottom: 7px;
  font-weight: 600;
  font-size: 14px;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 9px;
  font: inherit;
  resize: vertical;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: 2px solid #bbf7d0;
  border-color: #16a34a;
}

.form-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.btn-primary,
.btn-ghost {
  display: inline-block;
  padding: 9px 18px;
  border-radius: 9px;
  font-size: 14px;
  text-decoration: none;
  cursor: pointer;
}

.btn-primary {
  border: 1px solid #16a34a;
  background: #16a34a;
  color: #ffffff;
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-ghost {
  border: 1px solid #d1d5db;
  background: #ffffff;
  color: #374151;
}

.form-error {
  color: #b91c1c;
  background: #fef2f2;
  padding: 9px 12px;
  border-radius: 8px;
}

.form-success {
  color: #166534;
  background: #f0fdf4;
  padding: 9px 12px;
  border-radius: 8px;
}

.form-muted {
  color: #6b7280;
}
</style>
