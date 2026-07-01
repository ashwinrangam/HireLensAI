export function isValidEmail(value: string) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value.trim());
}

export function isValidPassword(value: string) {
  return value.length >= 8;
}

export function passwordsMatch(password: string, confirm: string) {
  return password === confirm;
}

export function isValidOtp(value: string) {
  return /^\d{6}$/.test(value);
}

export function isRequired(value: string) {
  return value.trim().length > 0;
}
