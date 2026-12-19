export const PASSWORD_RULE =
  'Password must be 8 to 72 characters and include one letter, one number and one special character.';

export function isStrongPassword(password) {
  return /^(?=.*[A-Za-z])(?=.*\d)(?=.*[^A-Za-z0-9]).{8,72}$/.test(password);
}