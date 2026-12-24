#!/usr/bin/env bash
# Публикация jar уже вышедшего GitHub-релиза на Modrinth.
# Не создаёт и не изменяет релизы на GitHub.
#
# Обязательные переменные:
#   TAG  — тег релиза, например v1.0.0
#
# Необязательные:
#   DIST_DIR              каталог с jar (по умолчанию dist). Если нужного
#                         файла нет, скрипт скачает ассеты через gh.
#   CHANGELOG_FILE        готовый текст заметок; иначе тело GitHub-релиза
#   MODRINTH_PROJECT_ID   по умолчанию xRYHBcAy
#   MODRINTH_TOKEN        если пусто — предупреждение и выход 0
#   MODRINTH_API_BASE     по умолчанию https://api.modrinth.com/v2
#   GH_REPO               по умолчанию Sollarix-Software/mcfriend-advanced
#   DRY_RUN=1             только показать, что было бы загружено
#
# Зависимости: bash, jq, curl, sha1sum, sha512sum, gh (если нужно скачать
# ассеты или заметки).
set -euo pipefail

# Никогда не включаем xtrace: в env может быть MODRINTH_TOKEN.
set +x

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=tools/publish-common.sh
source "${SCRIPT_DIR}/publish-common.sh"

API_BASE="${MODRINTH_API_BASE:-https://api.modrinth.com/v2}"
PROJECT_ID="${MODRINTH_PROJECT_ID:-xRYHBcAy}"
FABRIC_API_ID="${FABRIC_API_PROJECT_ID:-P7dR8mSH}"
USER_AGENT="${MODRINTH_USER_AGENT:-Sollarix-Software/mcfriend-advanced (https://github.com/Sollarix-Software/mcfriend-advanced)}"
DIST_DIR="${DIST_DIR:-dist}"
REPO="${GH_REPO:-Sollarix-Software/mcfriend-advanced}"
DRY_RUN="${DRY_RUN:-0}"

modrinth_version_type() {
  release_channel "$1"
}

# HTTP-запрос к Modrinth.
# Не вызывать в $(...): иначе статус останется в подставляемом подшелле.
# Результат: MR_HTTP_STATUS (код) и MR_HTTP_BODY (путь к файлу тела).
modrinth_request() {
  MR_HTTP_STATUS=""
  MR_HTTP_BODY="$(mktemp)"
  local args=(-sS -A "$USER_AGENT" -o "$MR_HTTP_BODY" -w '%{http_code}')
  if [ -n "${MODRINTH_TOKEN:-}" ]; then
    args+=(-H "Authorization: Bearer ${MODRINTH_TOKEN}")
  fi
  local code
  # Сеть/DNS — отдельная ошибка, чтобы не молча проглатывать сбой curl.
  if ! code="$(curl "${args[@]}" "$@")"; then
    echo "curl не смог обратиться к Modrinth." >&2
    rm -f "$MR_HTTP_BODY"
    MR_HTTP_BODY=""
    return 1
  fi
  MR_HTTP_STATUS="$code"
}

# Загружает список версий проекта в указанный файл (JSON-массив).
# При 404 с токеном или без — пустой массив и предупреждение, не падаем:
# проект может быть ещё на модерации, тогда дубли ловим по хешу и по 400.
load_project_versions() {
  local out="$1"
  modrinth_request -G "${API_BASE}/project/${PROJECT_ID}/version"
  case "$MR_HTTP_STATUS" in
    200)
      if jq -e 'type=="array"' "$MR_HTTP_BODY" >/dev/null 2>&1; then
        cp "$MR_HTTP_BODY" "$out"
      else
        echo "::warning::Неожиданный ответ списка версий Modrinth, считаем список пустым" >&2
        echo '[]' > "$out"
      fi
      ;;
    404)
      echo "::warning::Проект $PROJECT_ID пока не отдаёт список версий (HTTP 404). Дубли будем искать по хешу файла." >&2
      echo '[]' > "$out"
      ;;
    401|403)
      echo "Нет доступа к списку версий Modrinth (HTTP $MR_HTTP_STATUS). Проверьте MODRINTH_TOKEN и право Create versions." >&2
      cat "$MR_HTTP_BODY" >&2 || true
      rm -f "$MR_HTTP_BODY"
      return 1
      ;;
    *)
      echo "Не удалось получить список версий Modrinth (HTTP $MR_HTTP_STATUS)." >&2
      cat "$MR_HTTP_BODY" >&2 || true
      rm -f "$MR_HTTP_BODY"
      return 1
      ;;
  esac
  rm -f "$MR_HTTP_BODY"
}

# Ищет версию проекта с тем же version_number. Печатает id или пусто.
find_version_by_number() {
  local versions_file="$1"
  local number="$2"
  jq -r --arg n "$number" '.[] | select(.version_number==$n) | .id' "$versions_file" | head -1
}

# GET /version_file/{hash}?algorithm=sha1|sha512
# Печатает: FOUND <id> <version_number>  или  MISS  или  ERROR
lookup_version_by_hash() {
  local algorithm="$1"
  local hash="$2"
  modrinth_request -G "${API_BASE}/version_file/${hash}" --data-urlencode "algorithm=${algorithm}"
  case "$MR_HTTP_STATUS" in
    200)
      local id number proj
      id="$(jq -r '.id // empty' "$MR_HTTP_BODY")"
      number="$(jq -r '.version_number // empty' "$MR_HTTP_BODY")"
      proj="$(jq -r '.project_id // empty' "$MR_HTTP_BODY")"
      if [ -z "$id" ]; then
        echo "ERROR"
        rm -f "$MR_HTTP_BODY"
        return 0
      fi
      if [ -n "$proj" ] && [ "$proj" != "$PROJECT_ID" ]; then
        # Тот же файл на чужом проекте — это не наш дубль.
        echo "MISS"
        rm -f "$MR_HTTP_BODY"
        return 0
      fi
      printf 'FOUND %s %s\n' "$id" "$number"
      ;;
    404)
      echo "MISS"
      ;;
    *)
      echo "Не удалось проверить файл по $algorithm (HTTP $MR_HTTP_STATUS)." >&2
      cat "$MR_HTTP_BODY" >&2 || true
      echo "ERROR"
      ;;
  esac
  rm -f "$MR_HTTP_BODY"
}

build_data_json() {
  local name="$1"
  local number="$2"
  local changelog="$3"
  local version_type="$4"
  local mc="$5"
  local loader="$6"
  local file_part="$7"
  local featured="$8"
  local deps='[]'
  if [ "$loader" = "fabric" ]; then
    deps="$(jq -n --arg id "$FABRIC_API_ID" '[{project_id:$id, dependency_type:"required"}]')"
  fi
  jq -n \
    --arg name "$name" \
    --arg number "$number" \
    --arg changelog "$changelog" \
    --arg vtype "$version_type" \
    --arg mc "$mc" \
    --arg loader "$loader" \
    --arg project "$PROJECT_ID" \
    --arg file "$file_part" \
    --argjson featured "$featured" \
    --argjson deps "$deps" \
    '{
      name: $name,
      version_number: $number,
      changelog: $changelog,
      dependencies: $deps,
      game_versions: [$mc],
      version_type: $vtype,
      loaders: [$loader],
      featured: $featured,
      status: "listed",
      project_id: $project,
      file_parts: [$file],
      primary_file: $file,
      environment: "client_and_server"
    }'
}

# Возвращает 0, если это дубль (и печатает notice). 1 — не дубль. 2 — ошибка запроса.
is_duplicate() {
  local versions_file="$1"
  local number="$2"
  local sha1="$3"
  local sha512="$4"
  local existing

  existing="$(find_version_by_number "$versions_file" "$number")"
  if [ -n "$existing" ]; then
    echo "::notice::Пропускаем $number: на Modrinth уже есть версия с этим номером (id $existing)"
    return 0
  fi

  local result
  result="$(lookup_version_by_hash sha512 "$sha512")"
  case "$result" in
    FOUND*)
      echo "::notice::Пропускаем $number: такой же файл (sha512) уже в версии ${result#FOUND }"
      return 0
      ;;
    MISS) ;;
    *)
      return 2
      ;;
  esac

  result="$(lookup_version_by_hash sha1 "$sha1")"
  case "$result" in
    FOUND*)
      echo "::notice::Пропускаем $number: такой же файл (sha1) уже в версии ${result#FOUND }"
      return 0
      ;;
    MISS) ;;
    *)
      return 2
      ;;
  esac
  return 1
}

upload_version() {
  local data_json="$1"
  local jar_path="$2"
  local file_part="$3"
  # Поля формы: data (JSON) и часть с именем file_part, равным имени файла.
  local data_file
  data_file="$(mktemp)"
  printf '%s' "$data_json" > "$data_file"
  modrinth_request -X POST "${API_BASE}/version" \
    -F "data=@${data_file};type=application/json" \
    -F "${file_part}=@${jar_path};type=application/java-archive"
  rm -f "$data_file"
  case "$MR_HTTP_STATUS" in
    200)
      local id number
      id="$(jq -r '.id // empty' "$MR_HTTP_BODY")"
      number="$(jq -r '.version_number // empty' "$MR_HTTP_BODY")"
      echo "Загружено: $number (id ${id:-?})"
      rm -f "$MR_HTTP_BODY"
      return 0
      ;;
    400)
      if json_has_error_duplicate "$MR_HTTP_BODY"; then
        echo "::notice::Пропускаем ${file_part}: Modrinth ответил, что такая версия или файл уже есть (HTTP 400)"
        cat "$MR_HTTP_BODY" >&2 || true
        rm -f "$MR_HTTP_BODY"
        return 0
      fi
      echo "Modrinth отклонил ${file_part} (HTTP 400)." >&2
      cat "$MR_HTTP_BODY" >&2 || true
      rm -f "$MR_HTTP_BODY"
      return 1
      ;;
    *)
      echo "Не удалось загрузить ${file_part} (HTTP $MR_HTTP_STATUS)." >&2
      cat "$MR_HTTP_BODY" >&2 || true
      rm -f "$MR_HTTP_BODY"
      return 1
      ;;
  esac
}

self_test() {
  local failed=0
  expect_type() {
    local tag="$1"
    local want="$2"
    local got
    got="$(modrinth_version_type "$tag")"
    if [ "$got" != "$want" ]; then
      echo "FAIL version_type $tag: ожидалось $want, получили $got" >&2
      failed=1
    else
      echo "ok version_type $tag -> $got"
    fi
  }
  expect_type v1.1.0 release
  expect_type v1.1.0-beta.1 beta
  expect_type v1.1.0-rc.1 beta
  expect_type v1.1.0-alpha.1 alpha
  expect_type v1.1.0-preview beta
  expect_type v1.1.0-ALPHA.1 alpha
  expect_type v1.2.0-rc.2 beta

  validate_tag v1.0.0
  validate_tag v1.1.0-rc.1
  validate_tag v1.1.0-alpha.1
  if validate_tag v1.2 >/dev/null 2>&1; then
    echo "FAIL: v1.2 должен быть отвергнут" >&2
    failed=1
  else
    echo "ok reject v1.2"
  fi
  if validate_tag v1.2.0.1 >/dev/null 2>&1; then
    echo "FAIL: v1.2.0.1 должен быть отвергнут" >&2
    failed=1
  else
    echo "ok reject v1.2.0.1"
  fi

  local tmp
  tmp="$(mktemp)"
  jq -n '[{id:"z0ibm3FV",version_number:"1.0.0"},{id:"abc",version_number:"1.0.0+1.21.1-fabric"}]' > "$tmp"
  if [ "$(find_version_by_number "$tmp" "1.0.0")" != "z0ibm3FV" ]; then
    echo "FAIL find_version_by_number 1.0.0" >&2
    failed=1
  else
    echo "ok find_version_by_number 1.0.0 -> z0ibm3FV"
  fi
  if [ -n "$(find_version_by_number "$tmp" "1.0.0+1.21.1-forge")" ]; then
    echo "FAIL find_version_by_number несуществующего номера" >&2
    failed=1
  else
    echo "ok find_version_by_number miss"
  fi
  rm -f "$tmp"

  if [ "$failed" -ne 0 ]; then
    echo "self-test: есть ошибки" >&2
    return 1
  fi
  echo "self-test: ок"
}

publish_all() {
  local tag="$1"
  validate_tag "$tag"
  local ver="${tag#v}"
  local vtype
  vtype="$(modrinth_version_type "$tag")"
  local featured=true
  if [ "$vtype" != "release" ]; then
    featured=false
  fi

  echo "Тег: $tag  версия: $ver  version_type: $vtype  featured: $featured  dry_run: $DRY_RUN"

  if [ -z "${MODRINTH_TOKEN:-}" ] && [ "$DRY_RUN" != "1" ]; then
    echo "::warning::MODRINTH_TOKEN не задан, публикацию на Modrinth пропускаем"
    return 0
  fi

  ensure_assets "$tag" "$ver" "$DIST_DIR" "$REPO" "Modrinth"

  local missing=0
  local suffix mc loader java_ver name
  while read -r suffix mc loader java_ver; do
    name="mcfriend-${ver}-${suffix}.jar"
    if [ ! -f "${DIST_DIR}/${name}" ]; then
      echo "НЕТ АССЕТА: $name" >&2
      missing=1
    fi
  done < <(publish_targets)
  if [ "$missing" -ne 0 ]; then
    echo "На Modrinth ничего не публикую: нет полного комплекта jar." >&2
    return 1
  fi

  local changelog
  changelog="$(load_changelog "$tag" "$REPO")"

  local versions_file
  versions_file="$(mktemp)"
  echo '[]' > "$versions_file"
  # В dry-run без токена публичный API у непубличного проекта отвечает 404 —
  # это ожидаемо, список версий считаем пустым и всё равно считаем хеши.
  if [ -n "${MODRINTH_TOKEN:-}" ] || [ "$DRY_RUN" = "1" ]; then
    if ! load_project_versions "$versions_file"; then
      if [ "$DRY_RUN" = "1" ] && [ -z "${MODRINTH_TOKEN:-}" ]; then
        echo "dry-run: без токена список версий недоступен, продолжаем с пустым списком"
        echo '[]' > "$versions_file"
      else
        rm -f "$versions_file"
        return 1
      fi
    fi
  fi

  local uploaded=0
  local skipped=0
  local failed=0

  while read -r suffix mc loader java_ver; do
    name="mcfriend-${ver}-${suffix}.jar"
    local path="${DIST_DIR}/${name}"
    local number="${ver}+${suffix}"
    local sha1 sha512
    sha1="$(sha1sum "$path" | awk '{print $1}')"
    sha512="$(sha512sum "$path" | awk '{print $1}')"
    echo "---- $name"
    echo "version_number: $number"
    echo "loaders: $loader  game_versions: $mc"
    echo "sha1: $sha1"
    echo "sha512: $sha512"

    local dup_rc=1
    if [ -n "${MODRINTH_TOKEN:-}" ] || [ "$DRY_RUN" = "1" ]; then
      is_duplicate "$versions_file" "$number" "$sha1" "$sha512" && dup_rc=0 || dup_rc=$?
      if [ "$dup_rc" -eq 2 ]; then
        echo "Проверка дубля для $number завершилась ошибкой." >&2
        failed=$((failed + 1))
        continue
      fi
      if [ "$dup_rc" -eq 0 ]; then
        skipped=$((skipped + 1))
        continue
      fi
    fi

    local data
    data="$(build_data_json "$number" "$number" "$changelog" "$vtype" "$mc" "$loader" "$name" "$featured")"

    if [ "$DRY_RUN" = "1" ]; then
      echo "dry-run: загрузили бы $name как $number ($vtype)"
      echo "$data" | jq '{name,version_number,version_type,game_versions,loaders,featured,dependencies,environment,project_id,file_parts}'
      uploaded=$((uploaded + 1))
      continue
    fi

    if upload_version "$data" "$path" "$name"; then
      uploaded=$((uploaded + 1))
    else
      failed=$((failed + 1))
    fi
  done < <(publish_targets)

  rm -f "$versions_file"
  echo "Итого: загружено $uploaded, пропущено $skipped, ошибок $failed"
  if [ "$failed" -ne 0 ]; then
    return 1
  fi
}

if [[ "${1:-}" == "--self-test" ]]; then
  self_test
  exit
fi
if [[ "${1:-}" == "--version-type" ]]; then
  validate_tag "${2:?нужен тег}"
  modrinth_version_type "$2"
  exit
fi

if [ -z "${TAG:-}" ]; then
  echo "Задайте TAG, например TAG=v1.0.0" >&2
  exit 1
fi
publish_all "$TAG"
