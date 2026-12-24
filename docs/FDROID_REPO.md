# The F-Droid repository

`https://manojdevarajulu.github.io/PocketAgent/repo` is built by `scripts/build-site.sh` and published
together with the website by `.github/workflows/pages.yml`.

## The signing key

F-Droid clients remember the key that signed a repository. It must never change. Create it once:

```bash
keytool -genkeypair -keystore fdroid.p12 -storetype PKCS12 -alias pocketagent-fdroid \
  -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Pocket Agent F-Droid"
```

`keytool` asks for a password. Then store both as repository secrets (run in Git Bash or a Linux shell):

```bash
base64 -w0 fdroid.p12 | gh secret set FDROID_KEYSTORE_BASE64
gh secret set FDROID_KEYSTORE_PASSWORD
```

Keep `fdroid.p12` and its password in a password manager or another safe backup, outside the repository.
If they are lost, everyone has to remove the repository and add it again.

Without these secrets the deployment fails on purpose and the published site stays as it was.
