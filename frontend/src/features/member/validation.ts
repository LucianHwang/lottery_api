/** 문제가 있으면 안내 문구를, 없으면 `undefined`를 돌려준다. */
type Problem = string | undefined

export function checkEmail(email: string): Problem {
  if (!email) return '이메일을 입력해 주세요.'
  return /^\S+@\S+\.\S+$/.test(email) ? undefined : '이메일 주소를 다시 확인해 주세요.'
}

export function checkNewPassword(password: string): Problem {
  if (password.length < 8) return '비밀번호는 8자 이상으로 정해 주세요.'
  // Supabase는 72바이트까지만 받는다. 한글은 한 글자가 3바이트다.
  return new TextEncoder().encode(password).length > 72 ? '비밀번호가 너무 길어요. 조금 줄여 주세요.' : undefined
}

export function checkPasswordAgain(password: string, again: string): Problem {
  if (!again) return '비밀번호를 한 번 더 입력해 주세요.'
  return password === again ? undefined : '비밀번호가 일치하지 않습니다.'
}

export function checkNickname(nickname: string): Problem {
  return nickname.trim().length < 2 ? '닉네임은 2자 이상으로 정해 주세요.' : undefined
}

export function checkAgreements({ terms, privacy }: { terms: boolean; privacy: boolean }): Problem {
  return terms && privacy ? undefined : '이용약관과 개인정보 처리방침에 동의해 주세요.'
}
