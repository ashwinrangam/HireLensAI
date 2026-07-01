# Branch protection and required CI checks

Configure these settings in GitHub after pushing the backend repository.

## Required status checks

In **Settings → Branches → Branch protection rules**, add rules for `main` and `develop` with:

| Required check | Workflow job |
|----------------|--------------|
| Lint & Format | `Lint & Format` from **Backend CI** |
| Build & Test | `Build & Test` from **Backend CI** |
| Docker Build | `Docker Build` from **Backend CI** |

Recommended protection options:

- Require a pull request before merging
- Require status checks to pass before merging
- Require branches to be up to date before merging
- Do not allow bypassing the configured protections (except admins, if desired)

Preview deployments run separately via **Deploy Preview** and should not block merge unless your team chooses to require that job as well.

## Pull request workflow

1. Open a PR targeting `main` or `develop`.
2. GitHub Actions runs **Backend CI** automatically.
3. **Deploy Preview** builds a preview image and posts deployment status to the PR.
4. Merge is blocked until required CI checks pass.

## Repository secrets (preview deployment)

| Secret | Required | Description |
|--------|----------|-------------|
| `PREVIEW_BASE_URL` | No | Base URL for preview environments (e.g. `https://preview.hirelens.dev`) |
| `PREVIEW_DEPLOY_WEBHOOK_URL` | No | Webhook invoked to promote the built image to a preview environment |

When secrets are not configured, the preview workflow still validates the Docker build and posts a placeholder preview URL to the PR.

## GitHub environments

Create a **preview** environment in **Settings → Environments** if you want deployment approvals or environment-scoped secrets for preview promotion.

## Local parity with CI

Run the same checks locally before opening a PR:

```bash
./mvnw spotless:check
./mvnw clean verify
docker build -t hirelens-backend:local .
```

Apply formatting fixes:

```bash
./mvnw spotless:apply
```
