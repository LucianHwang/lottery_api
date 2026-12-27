-- Supabase는 새 테이블마다 anon, authenticated 역할에 읽기와 쓰기 권한을 준다.
-- 이 역할은 브라우저에 공개되는 키로 접속할 때 쓰인다. 데이터는 백엔드로만 다루므로 권한을 모두 없앤다.
-- Docker DB에는 이 역할이 없어서 아무 일도 하지 않는다.
DO $$
DECLARE
    api_role TEXT;
BEGIN
    FOR api_role IN
        SELECT rolname FROM pg_roles WHERE rolname IN ('anon', 'authenticated')
    LOOP
        EXECUTE format('REVOKE ALL ON ALL TABLES IN SCHEMA public FROM %I', api_role);
        EXECUTE format('REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM %I', api_role);
        -- 앞으로 만들 테이블에도 권한이 붙지 않게 한다.
        EXECUTE format('ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON TABLES FROM %I', api_role);
        EXECUTE format('ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON SEQUENCES FROM %I', api_role);
    END LOOP;
END
$$;
