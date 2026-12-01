import { z } from 'zod'

// 서버 SignupRequest와 같은 규칙: 영문·숫자 필수, 8~20자, 특수문자는 !@#$%^&*()_+=- 만 허용
export const PASSWORD_RULE =
  /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d!@#$%^&*()_+=-]{8,20}$/
// 비밀번호 칸 아래에 항상 보여주는 안내 문구. 규칙에 안 맞으면 빨간색으로 바뀐다 (Figma 시안)
// Figma 문구 형식("영문/숫자/특수문자 중 2가지 포함 20자 내")을 서버 규칙에 맞게 고친 것
export const PASSWORD_HINT =
  '영문/숫자 포함 8~20자 (특수문자 !@#$%^&*()_+=- 사용 가능)'

export const signupSchema = z
  .object({
    email: z.email({ error: '유효한 이메일을 입력해주세요.' }),
    password: z.string().regex(PASSWORD_RULE, PASSWORD_HINT),
    passwordConfirm: z.string(),
  })
  .refine((data) => data.password === data.passwordConfirm, {
    message: '비밀번호가 일치하지 않습니다.',
    path: ['passwordConfirm'],
  })

export type SignupFormValues = z.infer<typeof signupSchema>
