-- ============================================================
--  전체 스키마 (테이블 · 제약조건 · 인덱스)
--  실행 순서: ddl.sql → master-data.sql
-- ============================================================

-- ============================================================
--  1. ENUM 타입
-- ============================================================

-- CREATE TYPE repeat_type AS ENUM ('NONE', 'DAILY', 'WEEKLY', 'MONTHLY');
-- CREATE TYPE delete_scope AS ENUM ('ONLY_THIS', 'ALL_FUTURE');
-- CREATE TYPE plan_type AS ENUM ('FREE', 'MONTHLY', 'YEARLY');
-- CREATE TYPE provider AS ENUM ('KAKAO', 'APPLE', 'GOOGLE');
-- CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');
-- CREATE TYPE interaction_type AS ENUM ('PET', 'FEED', 'PLAY');
-- CREATE TYPE achievement_type AS ENUM ('FIRST_CATEGORY_COMPLETE', 'CATEGORY_HALF_COMPLETE', 'CATEGORY_ALL_COMPLETE',
-- 'TOTAL_COMPLTE_COUNT', 'HIDDEN_ACHIEVEMENT', 'STREAK', 'SPIRIT_LEVEL', 'USER_LEVEL', 'SPIRIT_MASTER', 'CATEGORY_MASTER','BADGE_COLLECTOR');
-- CREATE TYPE notification_category AS ENUM ('SYSTEM', 'EVENT', 'SPIRIT');
-- CREATE TYPE spirit_trait AS ENUM ('CURIOUS', 'EASYGOING', 'ACTIVE', 'SOCIABLE', 'CAUTIOUS', 'METICULOUS', 'PLAYFUL', 'INDEPENDENT');
-- CREATE TYPE spirit_action_place AS ENUM ('BOOKSHELF', 'WORKBENCH', 'FRONT_YARD', 'TEA_TABLE', 'BED');

-- ============================================================
--  2. 사용자 관련 테이블
-- ============================================================
-- 사용자 테이블
CREATE TABLE users
(
    id                        BIGSERIAL PRIMARY KEY,
    email                     VARCHAR(255),                                  -- null: social login
    password                  VARCHAR(255),                                  -- null: social login
    nickname                  VARCHAR(50) NOT NULL,
    email_verification_status VARCHAR(30) NOT NULL     DEFAULT 'UNVERIFIED', -- email_verification_status ENUM (UNVERIFIED, VERIFIED, NEEDS_REVERIFICATION)
    role                      VARCHAR(20) NOT NULL     DEFAULT 'USER',       -- user_role ENUM
    is_premium                BOOLEAN     NOT NULL     DEFAULT FALSE,
    representative_spirit_id  BIGINT,                                        -- spirits FK (순환 참조. ALTER로 후처리)
    deleted_at                TIMESTAMP WITH TIME ZONE,                      -- soft delete
    created_at                TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at                TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email)
);

-- 소셜 계정 연동 테이블
CREATE TABLE user_social_accounts
(
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT       NOT NULL,
    provider         VARCHAR(20)  NOT NULL, -- provider ENUM
    provider_user_id VARCHAR(255) NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_social_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_user_provider UNIQUE (user_id, provider),
    CONSTRAINT uq_provider_user_id UNIQUE (provider, provider_user_id)
);

-- 리프레시 토큰 테이블
CREATE TABLE refresh_tokens
(
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT                   NOT NULL,
    token      VARCHAR(512)             NOT NULL UNIQUE,
    is_revoked BOOLEAN                  NOT NULL DEFAULT FALSE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE          DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- 이메일 인증 코드 테이블 (6자리 숫자, 5분 유효). 회원가입 이전에 발급되므로 특정 유저에 종속되지 않음
CREATE TABLE email_verification_codes
(
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255)             NOT NULL, -- 인증 대상 이메일
    code        VARCHAR(6)               NOT NULL, -- 6자리 숫자 코드 (여러 이메일이 동시에 같은 코드를 받을 수 있어 UNIQUE 아님)
    verified_at TIMESTAMP WITH TIME ZONE,          -- null: 미사용
    expires_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_email_verification_codes_email ON email_verification_codes (email);

-- 비밀번호 찾기 인증번호 (사용자당 최신 1개만 유효, 인증번호는 해시로 저장)
CREATE TABLE password_reset_codes
(
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT                   NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    code_hash       VARCHAR(100)             NOT NULL,           -- BCrypt 해시
    failed_attempts INT                      NOT NULL DEFAULT 0, -- 5회 틀리면 무효
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL,           -- 발급 후 10분
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_password_reset_codes_user ON password_reset_codes (user_id);

-- 최근 검색어 (계정 단위로 저장해 안드로이드·데스크톱·웹이 같은 목록을 봄. 사용자당 최근 10개만 유지)
CREATE TABLE search_histories
(
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT                   NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    keyword     VARCHAR(50)              NOT NULL,
    searched_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_search_histories_user_keyword UNIQUE (user_id, keyword)
);
CREATE INDEX idx_search_histories_user_searched ON search_histories (user_id, searched_at DESC);

-- 구독/프리미엄 테이블
CREATE TABLE subscriptions
(
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT      NOT NULL UNIQUE,
    plan_type  VARCHAR(50) NOT NULL     DEFAULT 'FREE', -- plan_type ENUM
    started_at TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE,
    auto_renew BOOLEAN     NOT NULL     DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_subscriptions_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ============================================================
--  3. 정령 관련 테이블
-- ============================================================
-- 정령 테이블
CREATE TABLE spirits
(
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT      NOT NULL,
    spirit_name     VARCHAR(50) NOT NULL     DEFAULT '아기 정령',
    exp             INT         NOT NULL     DEFAULT 0, -- 특성 경험치 (할 일 완료로 누적, 완료 취소로 줄지 않음)
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_spirits_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

ALTER TABLE users
    ADD CONSTRAINT fk_users_rep_spirit
        FOREIGN KEY (representative_spirit_id) REFERENCES spirits (id) ON DELETE SET NULL;

--  정령 상호작용 로그 테이블 (일일 횟수 제한 체크용)
CREATE TABLE spirit_interactions
(
    id               BIGSERIAL PRIMARY KEY,
    spirit_id        BIGINT      NOT NULL,
    user_id          BIGINT      NOT NULL,
    interaction_type VARCHAR(20) NOT NULL, -- interaction_type ENUM
    interacted_at    TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interactions_spirit FOREIGN KEY (spirit_id) REFERENCES spirits (id) ON DELETE CASCADE,
    CONSTRAINT fk_interactions_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
--  3-1. 정령 육성(알 선택 ~ 성장 ~ 성체) 시스템
-- ------------------------------------------------------------

-- 알 마스터 (초기 튜토리얼 이후 3~5개 중 1개 선택)
-- 콘텐츠(이름/설명/이미지)는 기획 확정 전까지 TBD. 최소 1개는 튜토리얼 기본알로 시드 필요
CREATE TABLE spirit_egg_options
(
    id          BIGSERIAL PRIMARY KEY,
    code        VARCHAR(30) NOT NULL UNIQUE,
    egg_name    VARCHAR(50) NOT NULL,
    description TEXT,
    asset_key       VARCHAR(100) NOT NULL, -- Unity 클라이언트가 번들에서 찾는 알 모양 식별자
    image_url       TEXT         NOT NULL, -- 웹용 알 이미지 URL (CDN 업로드 전에는 더미 URL)
    image_file_name VARCHAR(150) NOT NULL, -- 알 이미지 파일명
    is_tutorial BOOLEAN     NOT NULL DEFAULT FALSE, -- 최초 가입 튜토리얼에서 고정 제공되는 알인지
    is_active   BOOLEAN     NOT NULL DEFAULT TRUE,
    sort_order  INT         NOT NULL DEFAULT 0
);

-- 정령별 선천기질 (2~3개 부여, 화면에는 수치가 아닌 태그로만 노출)
CREATE TABLE spirit_traits
(
    id          BIGSERIAL PRIMARY KEY,
    spirit_id   BIGINT      NOT NULL,
    trait VARCHAR(20) NOT NULL, -- spirit_trait ENUM
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_spirit_traits_spirit FOREIGN KEY (spirit_id) REFERENCES spirits (id) ON DELETE CASCADE,
    CONSTRAINT uq_spirit_trait UNIQUE (spirit_id, trait)
);

-- 행동장소 마스터 (5곳 고정)
CREATE TABLE spirit_action_places
(
    id                    BIGSERIAL PRIMARY KEY,
    code                  VARCHAR(30) NOT NULL UNIQUE, -- spirit_action_place ENUM
    place_name            VARCHAR(50) NOT NULL,
    representative_action VARCHAR(50) NOT NULL,
    sort_order            INT         NOT NULL DEFAULT 0
);

-- 장소별 행동예시 (오브젝트 설치 여부에 따라 노출되는 행동 구분)
CREATE TABLE spirit_place_actions
(
    id              BIGSERIAL PRIMARY KEY,
    place_id        BIGINT      NOT NULL,
    action_text     VARCHAR(50) NOT NULL,
    requires_object BOOLEAN     NOT NULL DEFAULT FALSE, -- 해당 장소의 오브젝트(가구)가 설치되어 있어야 노출되는 행동인지
    sort_order      INT         NOT NULL DEFAULT 0,
    CONSTRAINT fk_spirit_place_actions_place FOREIGN KEY (place_id) REFERENCES spirit_action_places (id) ON DELETE CASCADE
);

-- 카테고리별 정령 표현 문구 (TODO 완료 시 category 기준으로 노출)
CREATE TABLE category_spirit_actions
(
    id          BIGSERIAL PRIMARY KEY,
    category    VARCHAR(20)  NOT NULL, -- category_type ENUM 재사용
    action_text VARCHAR(100) NOT NULL,
    sort_order  INT          NOT NULL DEFAULT 0
);

CREATE INDEX idx_category_spirit_actions_category ON category_spirit_actions (category);

-- 정령의 집/숲 오브젝트(가구) 마스터
CREATE TABLE spirit_home_objects
(
    id          BIGSERIAL PRIMARY KEY,
    code        VARCHAR(30) NOT NULL UNIQUE,
    object_name VARCHAR(50) NOT NULL,
    place_id    BIGINT      NOT NULL,
    icon_url    TEXT,
    CONSTRAINT fk_spirit_home_objects_place FOREIGN KEY (place_id) REFERENCES spirit_action_places (id)
);

-- 유저가 설치한 오브젝트 (정령 세대가 바뀌어도 유지되는 "집"/"숲" 자산 = 남은 장식)
CREATE TABLE user_spirit_home_objects
(
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT NOT NULL,
    object_id    BIGINT NOT NULL,
    installed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_home_objects_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_home_objects_object FOREIGN KEY (object_id) REFERENCES spirit_home_objects (id),
    CONSTRAINT uq_user_home_object UNIQUE (user_id, object_id)
);

-- 정령이 실제로 수행한 장소/행동 로그(spirit_action_logs)는 tasks 테이블을 참조하므로
-- 4번 섹션(tasks 정의) 이후로 옮겨 정의함

-- 정령의 하루 기록 (일별 플레이버 로그)
CREATE TABLE spirit_daily_logs
(
    id         BIGSERIAL PRIMARY KEY,
    spirit_id  BIGINT NOT NULL,
    log_date   DATE   NOT NULL,
    content    TEXT   NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_spirit_daily_logs_spirit FOREIGN KEY (spirit_id) REFERENCES spirits (id) ON DELETE CASCADE,
    CONSTRAINT uq_spirit_daily_log UNIQUE (spirit_id, log_date)
);

-- 성체가 된 정령이 보낸 편지
CREATE TABLE spirit_letters
(
    id        BIGSERIAL PRIMARY KEY,
    spirit_id BIGINT NOT NULL,
    user_id   BIGINT NOT NULL,
    content   TEXT   NOT NULL,
    sent_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    read_at   TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_spirit_letters_spirit FOREIGN KEY (spirit_id) REFERENCES spirits (id) ON DELETE CASCADE,
    CONSTRAINT fk_spirit_letters_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- 성체가 된 정령이 여행에서 얻은 발견물
CREATE TABLE spirit_discoveries
(
    id            BIGSERIAL PRIMARY KEY,
    spirit_id     BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    item_name     VARCHAR(100) NOT NULL,
    description   TEXT,
    icon_url      TEXT,
    discovered_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_spirit_discoveries_spirit FOREIGN KEY (spirit_id) REFERENCES spirits (id) ON DELETE CASCADE,
    CONSTRAINT fk_spirit_discoveries_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- 정령 종류 마스터 (정령도감의 한 칸). 종류마다 외형은 하나(이 테이블의 이미지)이며,
-- 사용자는 종류당 정령을 1마리만 보유한다. 버릇은 외형이 아니라 Unity 동작·소품으로 표현
CREATE TABLE spirit_species
(
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(30)  NOT NULL UNIQUE,
    species_name    VARCHAR(50)  NOT NULL,
    description     TEXT,
    sort_order      INT          NOT NULL DEFAULT 0,
    asset_key       VARCHAR(100) NOT NULL, -- Unity 클라이언트가 번들에서 찾는 공통 식별자
    image_url       TEXT         NOT NULL, -- 웹용 이미지 URL (CDN 업로드 전에는 더미 URL)
    image_file_name VARCHAR(150) NOT NULL, -- 이미지 파일명 (asset_key 기반)
    sad_asset_key       VARCHAR(100) NOT NULL, -- 슬픈 표정 (회원탈퇴 화면 등). Unity 번들 식별자
    sad_image_url       TEXT         NOT NULL, -- 슬픈 표정 웹용 이미지 URL (CDN 업로드 전에는 더미 URL)
    sad_image_file_name VARCHAR(150) NOT NULL, -- 슬픈 표정 이미지 파일명
    meet_asset_key       VARCHAR(100),          -- 정령 만나기 화면용(잘린) 이미지. Unity 번들 식별자. 없으면 기본 이미지 사용
    meet_image_url       TEXT,                  -- 정령 만나기 화면용 웹 이미지 URL. 없으면 기본 이미지 사용
    meet_image_file_name VARCHAR(150)           -- 정령 만나기 화면용 이미지 파일명. 없으면 기본 이미지 사용
);

-- spirits 테이블 확장: 알/종류/호감도
ALTER TABLE spirits
    ADD COLUMN egg_option_id BIGINT REFERENCES spirit_egg_options (id),
    ADD COLUMN species_id         BIGINT REFERENCES spirit_species (id),  -- 정령 종류 (종류당 1마리)
    ADD COLUMN affection          INT         NOT NULL DEFAULT 0,         -- 호감도 0~100%. 할 일 완료 1회당 +1, 감소 없음. 단계(1~5)는 20%마다 1단계
    ADD COLUMN is_important       BOOLEAN     NOT NULL DEFAULT FALSE; -- 사용자가 지정한 중요 표시

CREATE UNIQUE INDEX uq_spirits_user_species ON spirits (user_id, species_id);

-- 정령 만나기: 재화를 내고 알 후보(기본 3개, 남은 종류가 적으면 그 수만큼)를 받은 뒤 1개를 고른다.
-- 알마다 들어 있는 정령은 서버가 미리 정해 저장하고, 고르기 전에는 클라이언트에 알 모양만 알려준다.
-- 고르기 전까지 다시 요청해도 같은 후보가 나온다 (다시 뽑기 방지)
CREATE TABLE spirit_meets
(
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT                   NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    status              VARCHAR(20)              NOT NULL DEFAULT 'PENDING', -- PENDING(선택 대기) | COMPLETED(선택 완료)
    cost                BIGINT                   NOT NULL,                   -- 지불한 재화
    selected_species_id BIGINT REFERENCES spirit_species (id),               -- 고른 종류 (선택 전 null)
    spirit_id           BIGINT REFERENCES spirits (id) ON DELETE SET NULL,   -- 생성된 정령 (선택 전 null)
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at        TIMESTAMP WITH TIME ZONE
);
-- 사용자당 선택 대기 중인 만나기는 1개만 (동시 요청으로 재화가 두 번 빠지지 않도록)
CREATE UNIQUE INDEX uq_spirit_meets_user_pending ON spirit_meets (user_id) WHERE status = 'PENDING';

CREATE TABLE spirit_meet_candidates
(
    meet_id       BIGINT NOT NULL REFERENCES spirit_meets (id) ON DELETE CASCADE,
    position      INT    NOT NULL, -- 알 위치 (0부터). 선택 요청의 slot
    species_id    BIGINT NOT NULL REFERENCES spirit_species (id),     -- 알 속 정령 (선택 전에는 비공개)
    egg_option_id BIGINT NOT NULL REFERENCES spirit_egg_options (id), -- 보여줄 알 모양 (정령과 무관하게 무작위)
    PRIMARY KEY (meet_id, position)
);

-- ============================================================
--  4. 할 일 관련 테이블
-- ============================================================
-- 할 일
CREATE TABLE tasks
(
    id                   BIGSERIAL PRIMARY KEY,
    user_id              BIGINT       NOT NULL,
    title                VARCHAR(255) NOT NULL,
    start_date           DATE         NOT NULL,                   -- 단발성: 할 일 날짜 / 반복: 반복 시작일
    end_time             TIME,                                    -- 하루 종일이면 23:59:59
    repeat_type          VARCHAR(20)  NOT NULL    DEFAULT 'NONE', -- NONE / DAILY / WEEKLY / MONTHLY
    repeat_end_date      DATE,
    growth_value         INT          NOT NULL    DEFAULT 10,     -- 서버가 계산하여 저장 (클라이언트 미전달)
    is_completed         BOOLEAN      NOT NULL    DEFAULT FALSE,  -- 단발성 전용. 반복은 routine_completions에 날짜별 기록
    is_important         BOOLEAN      NOT NULL    DEFAULT FALSE,
    is_all_day           BOOLEAN      NOT NULL    DEFAULT FALSE,
    exclude_holiday      BOOLEAN      NOT NULL    DEFAULT FALSE,
    notification_minutes INT,
    notification_at      TIMESTAMP WITH TIME ZONE,                -- 알림 발송 시각 (단발성만 저장, 반복은 null → 회차별 계산)
    completed_at         TIMESTAMP WITH TIME ZONE,
    created_at           TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tasks_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- 정령이 실제로 수행한 장소/행동 로그 (자주 했던 행동 및 장소 집계용). tasks를 참조하므로 여기서 정의
CREATE TABLE spirit_action_logs
(
    id          BIGSERIAL PRIMARY KEY,
    spirit_id   BIGINT NOT NULL,
    place_id    BIGINT NOT NULL,
    action_id   BIGINT, -- spirit_place_actions FK. 카테고리 문구 기반으로 발생한 경우 null
    task_id     BIGINT, -- 이 행동을 유발한 할 일. 정령 자체 행동인 경우 null
    occurred_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_spirit_action_logs_spirit FOREIGN KEY (spirit_id) REFERENCES spirits (id) ON DELETE CASCADE,
    CONSTRAINT fk_spirit_action_logs_place FOREIGN KEY (place_id) REFERENCES spirit_action_places (id),
    CONSTRAINT fk_spirit_action_logs_action FOREIGN KEY (action_id) REFERENCES spirit_place_actions (id),
    CONSTRAINT fk_spirit_action_logs_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE SET NULL
);

CREATE INDEX idx_spirit_action_logs_spirit ON spirit_action_logs (spirit_id, occurred_at DESC);

-- 매주 반복 요일 (WEEKLY)
CREATE TABLE IF NOT EXISTS task_repeat_days_of_week
(
    task_id
    BIGINT
    NOT
    NULL,
    day_of_week
    VARCHAR
(
    10
) NOT NULL,
    CONSTRAINT fk_rdow_task FOREIGN KEY
(
    task_id
) REFERENCES tasks
(
    id
) ON DELETE CASCADE,
    CONSTRAINT pk_task_repeat_days_of_week PRIMARY KEY
(
    task_id,
    day_of_week
)
    );

-- 매월 반복 일 (MONTHLY)
CREATE TABLE IF NOT EXISTS task_repeat_days_of_month
(
    task_id
    BIGINT
    NOT
    NULL,
    day_of_month
    INT
    NOT
    NULL,
    CONSTRAINT
    fk_rdom_task
    FOREIGN
    KEY
(
    task_id
) REFERENCES tasks
(
    id
) ON DELETE CASCADE,
    CONSTRAINT pk_task_repeat_days_of_month PRIMARY KEY
(
    task_id,
    day_of_month
)
    );

-- 반복 할 일의 날짜별 완료 기록 (repeat_type <> 'NONE' 전용)
CREATE TABLE routine_completions
(
    id              BIGSERIAL PRIMARY KEY,
    task_id         BIGINT                   NOT NULL,
    completion_date DATE                     NOT NULL,
    completed_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_routine_completions_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE CASCADE,
    CONSTRAINT uq_routine_completions UNIQUE (task_id, completion_date)
);

-- 할 일 완료로 대표 정령 경험치·호감도가 오른 기록 (완료 → 취소 → 재완료 시 중복 증가 방지용)
-- 완료 취소로 지우지 않음. 단발성은 task_id 기준 1회, 반복은 (task_id, completion_date) 기준 1회
CREATE TABLE task_affection_grants
(
    id              BIGSERIAL PRIMARY KEY,
    task_id         BIGINT                   NOT NULL,
    completion_date DATE                     NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_affection_grants_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE CASCADE,
    CONSTRAINT uq_task_affection_grants UNIQUE (task_id, completion_date)
);

-- 할 일 리마인드 알림 발송 기록 (알림 스케줄러의 중복 발송 방지용)
-- notify_at: 발송한 알림 시각. 수정·미루기로 알림 시각이 바뀌면 새 시각에 다시 발송
CREATE TABLE task_notification_logs
(
    id         BIGSERIAL PRIMARY KEY,
    task_id    BIGINT                   NOT NULL,
    notify_at  TIMESTAMP                NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_notification_logs_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE CASCADE,
    CONSTRAINT uq_task_notification_logs UNIQUE (task_id, notify_at)
);

-- 할 일 미루기 이력 (단발성 · 반복 공통, append-only 이벤트 로그)
-- 미룬 횟수는 COUNT(*) WHERE task_id=? AND original_date=? 로 구함
-- 반복 할 일의 현재 유효 날짜/시간은 같은 (task_id, original_date)의 최신(created_at) row 기준
CREATE TABLE task_postponements
(
    id             BIGSERIAL PRIMARY KEY,
    task_id        BIGINT NOT NULL,
    user_id        BIGINT NOT NULL, -- 리포트 집계용 비정규화
    original_date  DATE   NOT NULL, -- 반복: 반복 규칙상 원래 occurrence 날짜 / 단발성: 최초 예정일 (둘 다 불변, 집계 키)
    postponed_date DATE   NOT NULL, -- 이 이동으로 새로 정해진 날짜
    postponed_time TIME,
    created_at     TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_postponements_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE CASCADE,
    CONSTRAINT fk_task_postponements_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_task_postponements_user_original_date ON task_postponements (user_id, original_date);
CREATE INDEX idx_task_postponements_task_original_date ON task_postponements (task_id, original_date);

-- 공휴일 테이블
CREATE TABLE holiday
(
    id           BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    holiday_date DATE         NOT NULL UNIQUE,
    name         VARCHAR(255) NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_holiday_date ON holiday (holiday_date);

-- ============================================================
--  5. 공통 정보 or 설정 관련 테이블
-- ============================================================
-- 업적 마스터 테이블
CREATE TABLE achievement_config
(
    id           BIGSERIAL PRIMARY KEY,
    code         VARCHAR(100) NOT NULL UNIQUE,
    title        VARCHAR(255) NOT NULL,
    description  TEXT         NOT NULL,
    icon_url     TEXT,
    target_value INT          NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 사용자 업적 달성 테이블
CREATE TABLE user_achievements
(
    id                    BIGSERIAL PRIMARY KEY,
    user_id               BIGINT  NOT NULL,
    achievement_config_id BIGINT  NOT NULL,
    current_value         INT     NOT NULL         DEFAULT 0,
    is_unlocked           BOOLEAN NOT NULL         DEFAULT FALSE,
    unlocked_at           TIMESTAMP WITH TIME ZONE,
    created_at            TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_achievements_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_achievements_definition FOREIGN KEY (achievement_config_id) REFERENCES achievement_config (id) ON DELETE CASCADE,
    CONSTRAINT uq_user_achievement UNIQUE (user_id, achievement_config_id)
);

-- ============================================================
--  5-1. 재화 테이블
-- ============================================================
-- 단일 재화 잔액 (유저당 1행)
CREATE TABLE currency_wallets
(
    user_id    BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    balance    BIGINT NOT NULL          DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 재화 지급/소비 이력 (원장). task_id+task_completion_date가 할 일 완료 보상의 멱등성 키
-- (단발성은 한 번만, 반복은 날짜별로 지급되므로 둘의 조합이어야 함)
CREATE TABLE currency_transactions
(
    id                   BIGSERIAL PRIMARY KEY,
    user_id              BIGINT      NOT NULL,
    amount               BIGINT      NOT NULL, -- 양수: 지급, 음수: 소비
    reason               VARCHAR(30) NOT NULL, -- TASK_COMPLETE / DECORATION_PURCHASE / SPIRIT_MEET
    task_id              BIGINT,               -- TASK_COMPLETE 전용. 그 외 reason은 NULL
    task_completion_date DATE,                 -- TASK_COMPLETE 전용. 그 외 reason은 NULL
    created_at           TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_currency_transactions_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_currency_transactions_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE SET NULL,
    CONSTRAINT uq_currency_tx_task_completion UNIQUE (task_id, task_completion_date)
);

CREATE INDEX idx_currency_transactions_user ON currency_transactions (user_id, created_at DESC);

-- ============================================================
--  5-2. 장식(숲 꾸미기) 테이블
-- ============================================================
-- 상점 아이템(옷장 아이템) 마스터. 재화로 구매하면 계정에 보유되고, 옷장에서 정령별로 착용한다 (분류마다 1개)
-- category: CLOTHES(옷) | ACCESSORY(안경 등 소품) | COLOR(정령 색상)
CREATE TABLE decorations
(
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(30)  NOT NULL UNIQUE,
    decoration_name VARCHAR(50)  NOT NULL,
    price           BIGINT       NOT NULL,
    asset_key       VARCHAR(100) NOT NULL,
    image_url       TEXT,
    image_file_name VARCHAR(150),
    category        VARCHAR(20)  NOT NULL,
    sort_order      INT          NOT NULL DEFAULT 0 -- 같은 category 안에서 표시 순서 (작을수록 앞)
);

-- 유저가 구매(보유)한 상점 아이템
CREATE TABLE user_decorations
(
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT  NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    decoration_id BIGINT  NOT NULL REFERENCES decorations (id),
    purchased_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_favorite   BOOLEAN NOT NULL         DEFAULT FALSE, -- 옷장 즐겨찾기(★)
    CONSTRAINT uq_user_decoration UNIQUE (user_id, decoration_id)
);

-- 정령별 착용 아이템 (옷장 저장). 정령 1마리당 category마다 1개. 행이 없으면 그 category는 착용 안 함
CREATE TABLE spirit_equipments
(
    id            BIGSERIAL PRIMARY KEY,
    spirit_id     BIGINT      NOT NULL REFERENCES spirits (id) ON DELETE CASCADE,
    category      VARCHAR(20) NOT NULL, -- CLOTHES | ACCESSORY | COLOR
    decoration_id BIGINT      NOT NULL REFERENCES decorations (id),
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_spirit_equipment UNIQUE (spirit_id, category)
);

-- ============================================================
--  15. 앱 설정 테이블
-- ============================================================
CREATE TABLE user_settings
(
    id                   BIGSERIAL PRIMARY KEY,
    user_id              BIGINT      NOT NULL UNIQUE,
    dark_mode            BOOLEAN     NOT NULL     DEFAULT FALSE,
    language             VARCHAR(10) NOT NULL     DEFAULT 'SYSTEM', -- language ENUM (SYSTEM, KO, EN, JA, ZH)
    dday_display_enabled BOOLEAN     NOT NULL     DEFAULT TRUE,     -- 플랜(task) 디데이 표시
    created_at           TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_settings_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ============================================================
--  16. 알림 설정 테이블
-- ============================================================
CREATE TABLE notification_settings
(
    id                       BIGSERIAL PRIMARY KEY,
    user_id                  BIGINT  NOT NULL UNIQUE,
    reminder_enabled         BOOLEAN NOT NULL         DEFAULT TRUE,  -- 리마인드 알림
    postponed_task_enabled   BOOLEAN NOT NULL         DEFAULT FALSE, -- 미룬 플랜 정기 알림
    routine_reminder_enabled BOOLEAN NOT NULL         DEFAULT TRUE,  -- 루틴 안내 알림
    streak_save_enabled      BOOLEAN NOT NULL         DEFAULT TRUE,  -- 스트릭(연속 달성) 세이브 알림
    night_push_enabled       BOOLEAN NOT NULL         DEFAULT FALSE, -- 야간 푸시 알림 수신
    created_at               TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at               TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_settings_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ============================================================
--  16-1. 알림 목록 테이블 (사용자에게 발송된 알림 이력)
-- ============================================================
CREATE TABLE notifications
(
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT      NOT NULL,
    category   VARCHAR(20) NOT NULL, -- notification_category ENUM (SYSTEM, EVENT, SPIRIT)
    content    TEXT        NOT NULL,
    is_read    BOOLEAN     NOT NULL     DEFAULT FALSE,
    read_at    TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ============================================================
--  16-2. 고객 지원 (공지사항, 이용 안내, FAQ, 약관 및 정책)
--  운영자가 SQL로 직접 등록. 본문(content)은 마크다운
-- ============================================================
CREATE TABLE notices
(
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(200)             NOT NULL,
    content      TEXT                     NOT NULL,
    is_pinned    BOOLEAN                  NOT NULL DEFAULT FALSE,             -- 상단 고정
    is_published BOOLEAN                  NOT NULL DEFAULT TRUE,              -- false면 노출 안 함
    published_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP, -- 게시 시각 (미래면 그때부터 노출)
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_notices_list ON notices (is_pinned DESC, published_at DESC, id DESC);

CREATE TABLE guides
(
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(200)             NOT NULL,
    content      TEXT                     NOT NULL,
    sort_order   INT                      NOT NULL DEFAULT 0, -- 작을수록 위
    is_published BOOLEAN                  NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE faqs
(
    id           BIGSERIAL PRIMARY KEY,
    category     VARCHAR(30)              NOT NULL,           -- 화면 표시용 분류명 (예: 계정, 정령, 할 일)
    question     VARCHAR(300)             NOT NULL,
    answer       TEXT                     NOT NULL,
    sort_order   INT                      NOT NULL DEFAULT 0, -- 작을수록 위
    is_published BOOLEAN                  NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 약관·정책은 개정 시 행을 수정하지 않고 새 버전을 추가 (이전 버전 열람 가능해야 함)
CREATE TABLE policies
(
    id             BIGSERIAL PRIMARY KEY,
    type           VARCHAR(30)              NOT NULL,           -- 예: TERMS_OF_SERVICE, PRIVACY_POLICY
    title          VARCHAR(100)             NOT NULL,           -- 예: 이용약관, 개인정보 처리방침
    version        VARCHAR(20)              NOT NULL,           -- 예: 1.0
    content        TEXT                     NOT NULL,
    effective_date DATE                     NOT NULL,           -- 시행일. 오늘 이전 중 가장 최근 버전이 현재 버전
    sort_order     INT                      NOT NULL DEFAULT 0, -- 목록 순서 (같은 type이면 같은 값)
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_policies_type_version UNIQUE (type, version)
);

-- ============================================================
--  17. 인덱스
-- ============================================================

-- 소셜 로그인 조회 (provider + provider_user_id)
CREATE INDEX idx_social_accounts_lookup ON user_social_accounts (provider, provider_user_id);

-- 리프레시 토큰 조회 및 유효 토큰 필터
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_active ON refresh_tokens (token) WHERE NOT is_revoked;

-- 정령 목록 / 인터랙션 일별 집계
CREATE INDEX idx_spirits_user ON spirits (user_id);
-- CREATE INDEX idx_interactions_user_date ON spirit_interactions (user_id, (interacted_at::date));
-- CREATE INDEX idx_interactions_user_date ON spirit_interactions (user_id, CAST(interacted_at AS DATE));

-- 할 일 기간 조회 (GET /api/task: user_id + start_date 범위)
CREATE INDEX idx_tasks_user_start_date ON tasks (user_id, start_date);
-- 알림 발송 대상 조회 (알림 서비스용)
CREATE INDEX idx_tasks_notification_at ON tasks (notification_at) WHERE notification_at IS NOT NULL;

-- 업적 진행 조회
CREATE INDEX idx_user_achievements_user ON user_achievements (user_id);

-- 알림 목록 조회 (커서 기반 페이지네이션: created_at, id 복합키로 seek)
CREATE INDEX idx_notifications_user_created ON notifications (user_id, created_at DESC, id DESC);