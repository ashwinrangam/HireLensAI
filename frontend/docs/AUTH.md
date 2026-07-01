# Authentication Screens

Skeleton authentication flows for the HireLensAI platform. These screens support parallel frontend and backend development before auth services are connected.

## Routes

| Screen | Path |
|--------|------|
| Login | `/auth/login` |
| Signup | `/auth/signup` |
| Forgot password | `/auth/forgot-password` |
| OTP verification | `/auth/otp` |

## Shared components

Located in `src/app/auth/`:

- **AuthLayout** — centered responsive shell with logo and back link
- **AuthCard** — consistent card wrapper for each screen
- **SocialLoginButtons** — Google and LinkedIn placeholders (disabled, "Coming soon")
- **validation.ts** — shared form validation helpers

## Forms

### Login (`/auth/login`)
- Email and password fields
- Required / format validation
- Links to forgot password and signup
- Social login placeholders

### Signup (`/auth/signup`)
- Name, email, password, confirm password
- Candidate / Employer role selection
- Password match validation
- Links to login

### Forgot password (`/auth/forgot-password`)
- Email submission
- Success placeholder message on valid submit
- Error message on invalid email

### OTP (`/auth/otp`)
- 6-digit OTP input
- Resend placeholder action
- Invalid code and expired code states (use `000000` to demo expired)

## Navigation

Screens link to each other via footer links and inline actions (e.g. forgot password, sign up). Landing page **Sign in** links to `/auth/login`.

## Development

```bash
npm run dev
```

Visit `http://localhost:5173/auth/login` (or the port shown in your terminal).

## Notes

Submit actions are placeholders until backend auth is integrated. Form validation runs client-side only.
