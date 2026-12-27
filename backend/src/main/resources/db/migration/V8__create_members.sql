-- 회원. 이메일과 비밀번호는 Supabase Auth가 가지므로 두지 않는다.
-- id는 Supabase 토큰의 sub와 같다. auth.users에는 외래키를 걸지 않는다.
CREATE TABLE members (
    id UUID PRIMARY KEY,
    nickname VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    terms_agreed_at TIMESTAMPTZ NOT NULL,
    privacy_agreed_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL,

    CONSTRAINT chk_members_status
        CHECK (status IN ('ACTIVE', 'WITHDRAWN', 'SUSPENDED'))
);
