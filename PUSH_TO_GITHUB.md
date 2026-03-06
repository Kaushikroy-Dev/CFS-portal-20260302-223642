# Push CFS to GitHub

Run these commands in **Terminal** (outside Cursor) from the project folder:

```bash
cd /Users/kaushik/Desktop/CFS

# 1. Initialize git (if not already)
git init

# 2. Add GitHub remote (with your token for auth)
git remote add origin https://<YOUR_GITHUB_PAT>@github.com/Kaushikroy-Dev/CFS-portal.git

# 3. Stage, commit, push
git add -A
git commit -m "Initial commit: CFS portal"
git branch -M main
git push -u origin main
```

If `origin` already exists:
```bash
git remote set-url origin https://<YOUR_GITHUB_PAT>@github.com/Kaushikroy-Dev/CFS-portal.git
```

**Security:** Revoke this token after pushing (GitHub → Settings → Developer settings → Personal access tokens) and create a new one for future use, since it was shared in chat.
