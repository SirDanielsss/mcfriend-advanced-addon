#!/usr/bin/env bash
# Публикация jar уже вышедшего GitHub-релиза на CurseForge.
# Не создаёт и не изменяет релизы на GitHub.
#
# Обязательные переменные:
#   TAG  — тег релиза, например v1.0.0
#
# Необязательные:
#   DIST_DIR               каталог с jar (по умолчанию dist). Если нужного
#                          файла нет, скрипт скачает ассеты через gh.
#   CHANGELOG_FILE         готовый текст заметок; иначе тело GitHub-релиза
#   CURSEFORGE_PROJECT_ID  числовой id проекта; если пусто — предупреждение и выход 0
#   CURSEFORGE_TOKEN       токен Author Upload API; если пусто — предупреждение и выход 0
#   CURSEFORGE_API_BASE    по умолчанию https://minecraft.curseforge.com
#   GH_REPO                по умолчанию Sollarix-Software/mcfriend-advanced
#   DRY_RUN=1              только показать, что было бы загружено
#
# Зависимости: bash, jq, curl, sha1sum, sha256sum, gh (если нужно скачать
# ассеты или заметки).
set -euo pipefail

# Никогда не включаем xtrace: в env может быть CURSEFORGE_TOKEN.
set +x

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=tools/publish-common.sh
source "${SCRIPT_DIR}/publish-common.sh"

API_BASE="${CURSEFORGE_API_BASE:-https://minecraft.curseforge.com}"
PROJECT_ID="${CURSEFORGE_PROJECT_ID:-}"
FABRIC_API_SLUG="${CURSEFORGE_FABRIC_API_SLUG:-fabric-api}"
USER_AGENT="${CURSEFORGE_USER_AGENT:-Sollarix-Software/mcfriend-advanced (https://github.com/Sollarix-Software/mcfriend-advanced)}"
DIST_DIR="${DIST_DIR:-dist}"
REPO="${GH_REPO:-Sollarix-Software/mcfriend-advanced}"
DRY_RUN="${DRY_RUN:-0}"

curseforge_release_type() {
  release_channel "$1"
}

curseforge_loader_name() {
  case "$1" in
    fabric) printf '%s\n' Fabric ;;
    forge) printf '%s\n' Forge ;;
    neoforge) printf '%s\n' NeoForge ;;
    *)
      echo "Неизвестный лоадер: $1" >&2
      return 1
      ;;
  esac
}

# HTTP-запрос к CurseForge Upload API.
# Не вызывать в $(...): иначе статус останется в подставляемом подшелле.
# Результат: CF_HTTP_STATUS (код) и CF_HTTP_BODY (путь к файлу тела).
curseforge_request() {
  CF_HTTP_STATUS=""
  CF_HTTP_BODY="$(mktemp)"
  local args=(-sS -A "$USER_AGENT" -o "$CF_HTTP_BODY" -w '%{http_code}')
  if [ -n "${CURSEFORGE_TOKEN:-}" ]; then
    args+=(-H "X-Api-Token: ${CURSEFORGE_TOKEN}")
  fi
  local code
  if ! code="$(curl "${args[@]}" "$@")"; then
    echo "curl не смог обратиться к CurseForge." >&2
    rm -f "$CF_HTTP_BODY"
    CF_HTTP_BODY=""
    return 1
  fi
  CF_HTTP_STATUS="$code"
}

load_game_endpoint() {
  local endpoint="$1"
  local out="$2"
  curseforge_request -G "${API_BASE}${endpoint}"
  case "$CF_HTTP_STATUS" in
    200)
      if ! jq -e 'type=="array"' "$CF_HTTP_BODY" >/dev/null 2>&1; then
        echo "Неожиданный ответ CurseForge для ${endpoint}." >&2
        cat "$CF_HTTP_BODY" >&2 || true
        rm -f "$CF_HTTP_BODY"
        return 1
      fi
      cp "$CF_HTTP_BODY" "$out"
      rm -f "$CF_HTTP_BODY"
      ;;
    401|403)
      echo "Нет доступа к ${endpoint} CurseForge (HTTP $CF_HTTP_STATUS). Проверьте CURSEFORGE_TOKEN." >&2
      cat "$CF_HTTP_BODY" >&2 || true
      rm -f "$CF_HTTP_BODY"
      return 1
      ;;
    *)
      echo "Не удалось получить ${endpoint} CurseForge (HTTP $CF_HTTP_STATUS)." >&2
      cat "$CF_HTTP_BODY" >&2 || true
      rm -f "$CF_HTTP_BODY"
      return 1
      ;;
  esac
}

seed_mock_game_metadata() {
  local types_out="$1"
  local versions_out="$2"
  cat > "$types_out" <<'EOF'
[
  {"id": 77784, "name": "Minecraft 1.21", "slug": "minecraft-1-21"},
  {"id": 9990,  "name": "Minecraft 1.20", "slug": "minecraft-1-20"},
  {"id": 70886, "name": "Minecraft 1.16", "slug": "minecraft-1-16"},
  {"id": 68441, "name": "Modloader",      "slug": "modloader"},
  {"id": 75208, "name": "Environment",    "slug": "environment"},
  {"id": 73242, "name": "Java",           "slug": "java"}
]
EOF
  cat > "$versions_out" <<'EOF'
[
  {"id": 11779, "gameVersionTypeID": 77784, "name": "1.21.1",   "slug": "1-21-1"},
  {"id": 9990,  "gameVersionTypeID": 9990,  "name": "1.20.1",   "slug": "1-20-1"},
  {"id": 8203,  "gameVersionTypeID": 70886, "name": "1.16.5",   "slug": "1-16-5"},
  {"id": 7499,  "gameVersionTypeID": 68441, "name": "Fabric",   "slug": "fabric"},
  {"id": 7498,  "gameVersionTypeID": 68441, "name": "Forge",    "slug": "forge"},
  {"id": 10150, "gameVersionTypeID": 68441, "name": "NeoForge", "slug": "neoforge"},
  {"id": 10726, "gameVersionTypeID": 75208, "name": "Client",   "slug": "client"},
  {"id": 10727, "gameVersionTypeID": 75208, "name": "Server",   "slug": "server"},
  {"id": 11135, "gameVersionTypeID": 73242, "name": "Java 21",  "slug": "java-21"},
  {"id": 9366,  "gameVersionTypeID": 73242, "name": "Java 17",  "slug": "java-17"}
]
EOF
}

# Подбирает массив числовых id для gameVersions: MC, лоадер, опционально Client/Server и Java.
resolve_game_versions() {
  local types_file="$1"
  local versions_file="$2"
  local mc="$3"
  local loader_raw="$4"
  local java_num="$5"
  local loader
  loader="$(curseforge_loader_name "$loader_raw")"

  # Серия MC: например "1.21.1" -> "minecraft-1-21".
  local series_slug
  series_slug="$(printf '%s' "$mc" | awk -F. '{ printf "minecraft-%s-%s", $1, $2 }')"

  local mc_id loader_id
  mc_id="$(jq -r --arg mc "$mc" --arg series "$series_slug" --slurpfile types "$types_file" '
    ($types[0] | map(select(.slug == $series) | .id)) as $exact_types
    | ($types[0] | map(
        select(((.slug // "") | test("^minecraft(-[0-9]+.*)?$"))
               and (((.name // "") | ascii_downcase | test("snapshot|beta|bukkit|plugin|addon")) | not))
        | .id
      )) as $mc_types
    | (
        [ .[] | select(.name == $mc and (.gameVersionTypeID as $t | ($exact_types | index($t)))) | .id ]
        + [ .[] | select(.name == $mc and (.gameVersionTypeID as $t | ($mc_types | index($t)))) | .id ]
      )[0] // empty
  ' "$versions_file")"

  if [ -z "$mc_id" ]; then
    echo "CurseForge не нашёл id версии Minecraft '$mc'." >&2
    return 1
  fi

  loader_id="$(jq -r --arg loader "$loader" --slurpfile types "$types_file" '
    ($types[0] | map(select((.slug // "") == "modloader" or ((.name // "") | ascii_downcase | test("^mod ?loaders?$"))) | .id)) as $loader_types
    | [ .[] | select((.gameVersionTypeID as $t | ($loader_types | index($t)))
                     and (.name == $loader or ((.slug // "") | ascii_downcase) == ($loader | ascii_downcase))) | .id ][0] // empty
  ' "$versions_file")"

  if [ -z "$loader_id" ]; then
    echo "CurseForge не нашёл id лоадера '$loader'." >&2
    return 1
  fi

  local extra_ids
  extra_ids="$(jq -c --arg jname "Java ${java_num}" --slurpfile types "$types_file" '
    ($types[0] | map(select((.slug // "") == "environment" or ((.name // "") | ascii_downcase) == "environment") | .id)) as $env_types
    | ($types[0] | map(select((.slug // "") == "java" or ((.name // "") | ascii_downcase) == "java") | .id)) as $java_types
    | [
        (.[] | select((.gameVersionTypeID as $t | ($env_types | index($t))) and (.name == "Client" or .name == "Server")) | .id),
        (.[] | select((.gameVersionTypeID as $t | ($java_types | index($t))) and .name == $jname) | .id)
      ]
  ' "$versions_file")"

  jq -n -c \
    --argjson mc "$mc_id" \
    --argjson loader "$loader_id" \
    --argjson extra "$extra_ids" \
    '[$mc, $loader] + $extra | unique'
}

build_metadata_json() {
  local display_name="$1"
  local changelog="$2"
  local release_type="$3"
  local game_versions_json="$4"
  local loader="$5"

  if [ "$loader" = "fabric" ]; then
    jq -n \
      --arg name "$display_name" \
      --arg changelog "$changelog" \
      --arg rtype "$release_type" \
      --argjson gvers "$game_versions_json" \
      --arg dep "$FABRIC_API_SLUG" \
      '{
        changelog: $changelog,
        changelogType: "markdown",
        displayName: $name,
        gameVersions: $gvers,
        releaseType: $rtype,
        relations: {
          projects: [
            {slug: $dep, type: "requiredDependency"}
          ]
        }
      }'
  else
    jq -n \
      --arg name "$display_name" \
      --arg changelog "$changelog" \
      --arg rtype "$release_type" \
      --argjson gvers "$game_versions_json" \
      '{
        changelog: $changelog,
        changelogType: "markdown",
        displayName: $name,
        gameVersions: $gvers,
        releaseType: $rtype
      }'
  fi
}

# Возвращает 0 при успехе или дубле (skipped), 1 при ошибке.
# Выставляет CF_UPLOAD_OUTCOME=uploaded|skipped
upload_curseforge_file() {
  local metadata_json="$1"
  local jar_path="$2"
  local file_name="$3"
  CF_UPLOAD_OUTCOME=""

  local meta_file
  meta_file="$(mktemp)"
  printf '%s' "$metadata_json" > "$meta_file"
  # Отправляем metadata через '<' как строковое поле формы без filename=...
  curseforge_request -X POST "${API_BASE}/api/projects/${PROJECT_ID}/upload-file" \
    -F "metadata=<${meta_file}" \
    -F "file=@${jar_path};type=application/java-archive"
  rm -f "$meta_file"

  case "$CF_HTTP_STATUS" in
    200|201)
      local id
      id="$(jq -r '.id // empty' "$CF_HTTP_BODY" 2>/dev/null || true)"
      echo "Загружено на CurseForge: ${file_name} (id ${id:-?})"
      rm -f "$CF_HTTP_BODY"
      CF_UPLOAD_OUTCOME="uploaded"
      return 0
      ;;
    400|409|422)
      if json_has_error_duplicate "$CF_HTTP_BODY"; then
        echo "::notice::Пропускаем ${file_name}: CurseForge ответил, что такой файл уже существует (HTTP $CF_HTTP_STATUS)"
        cat "$CF_HTTP_BODY" >&2 || true
        rm -f "$CF_HTTP_BODY"
        CF_UPLOAD_OUTCOME="skipped"
        return 0
      fi
      echo "CurseForge отклонил ${file_name} (HTTP $CF_HTTP_STATUS)." >&2
      cat "$CF_HTTP_BODY" >&2 || true
      rm -f "$CF_HTTP_BODY"
      return 1
      ;;
    *)
      echo "Не удалось загрузить ${file_name} на CurseForge (HTTP $CF_HTTP_STATUS)." >&2
      cat "$CF_HTTP_BODY" >&2 || true
      rm -f "$CF_HTTP_BODY"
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
    got="$(curseforge_release_type "$tag")"
    if [ "$got" != "$want" ]; then
      echo "FAIL release_type $tag: ожидалось $want, получили $got" >&2
      failed=1
    else
      echo "ok release_type $tag -> $got"
    fi
  }
  expect_type v1.0.2 release
  expect_type v1.1.0-rc.1 beta
  expect_type v1.1.0-alpha.1 alpha

  local types_tmp versions_tmp
  types_tmp="$(mktemp)"
  versions_tmp="$(mktemp)"
  seed_mock_game_metadata "$types_tmp" "$versions_tmp"
  # Проверка защиты от коллизий с чужими типами (например Bukkit 1.21.1).
  jq '. + [{"id": 999999, "name": "Bukkit", "slug": "bukkit"}]' "$types_tmp" > "${types_tmp}.2"
  mv "${types_tmp}.2" "$types_tmp"
  jq '. + [{"id": 55555, "gameVersionTypeID": 999999, "name": "1.21.1", "slug": "1-21-1"}]' "$versions_tmp" > "${versions_tmp}.2"
  mv "${versions_tmp}.2" "$versions_tmp"

  local got_gv
  got_gv="$(resolve_game_versions "$types_tmp" "$versions_tmp" "1.21.1" "fabric" "21")"
  if [ "$got_gv" != "[7499,10726,10727,11135,11779]" ]; then
    echo "FAIL resolve_game_versions fabric 1.21.1: $got_gv" >&2
    failed=1
  else
    echo "ok resolve_game_versions 1.21.1 fabric -> $got_gv"
  fi

  local got_16
  got_16="$(resolve_game_versions "$types_tmp" "$versions_tmp" "1.16.5" "fabric" "16")"
  if [ "$got_16" != "[7499,8203,10726,10727]" ]; then
    echo "FAIL resolve_game_versions fabric 1.16.5 (без Java 16): $got_16" >&2
    failed=1
  else
    echo "ok resolve_game_versions 1.16.5 fabric -> $got_16"
  fi

  local meta_fab meta_forge
  meta_fab="$(build_metadata_json "1.0.2+1.21.1-fabric" "notes" "release" "$got_gv" "fabric")"
  if [ "$(printf '%s' "$meta_fab" | jq -r '.relations.projects[0].slug')" != "fabric-api" ]; then
    echo "FAIL fabric relations" >&2
    failed=1
  else
    echo "ok fabric relations -> fabric-api"
  fi
  meta_forge="$(build_metadata_json "1.0.2+1.20.1-forge" "notes" "release" "[7498,9366,9990,10726,10727]" "forge")"
  if [ "$(printf '%s' "$meta_forge" | jq 'has("relations")')" != "false" ]; then
    echo "FAIL forge не должен иметь relations" >&2
    failed=1
  else
    echo "ok forge без relations"
  fi

  rm -f "$types_tmp" "$versions_tmp"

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
  local rtype
  rtype="$(curseforge_release_type "$tag")"

  echo "Тег: $tag  версия: $ver  releaseType: $rtype  dry_run: $DRY_RUN"

  if [ -z "${CURSEFORGE_TOKEN:-}" ] && [ "$DRY_RUN" != "1" ]; then
    echo "::warning::CURSEFORGE_TOKEN не задан, публикацию на CurseForge пропускаем"
    return 0
  fi
  if [ -z "${PROJECT_ID:-}" ] && [ "$DRY_RUN" != "1" ]; then
    echo "::warning::CURSEFORGE_PROJECT_ID не задан, публикацию на CurseForge пропускаем"
    return 0
  fi
  if [ -n "${PROJECT_ID:-}" ] && [[ ! "$PROJECT_ID" =~ ^[0-9]+$ ]]; then
    echo "CURSEFORGE_PROJECT_ID должен быть числовым ID проекта на CurseForge, получено: $PROJECT_ID" >&2
    return 1
  fi

  ensure_assets "$tag" "$ver" "$DIST_DIR" "$REPO" "CurseForge"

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
    echo "На CurseForge ничего не публикую: нет полного комплекта jar." >&2
    return 1
  fi

  local changelog
  changelog="$(load_changelog "$tag" "$REPO")"

  local types_file versions_file
  types_file="$(mktemp)"
  versions_file="$(mktemp)"
  if [ -n "${CURSEFORGE_TOKEN:-}" ]; then
    if ! load_game_endpoint "/api/game/version-types" "$types_file" || ! load_game_endpoint "/api/game/versions" "$versions_file"; then
      rm -f "$types_file" "$versions_file"
      return 1
    fi
  else
    echo "dry-run: без CURSEFORGE_TOKEN используем встроенную таблицу версий CurseForge"
    seed_mock_game_metadata "$types_file" "$versions_file"
  fi

  local uploaded=0
  local skipped=0
  local failed=0

  while read -r suffix mc loader java_ver; do
    name="mcfriend-${ver}-${suffix}.jar"
    local path="${DIST_DIR}/${name}"
    local display="${ver}+${suffix}"
    local sha1 sha256
    sha1="$(sha1sum "$path" | awk '{print $1}')"
    sha256="$(sha256sum "$path" | awk '{print $1}')"
    echo "---- $name"
    echo "displayName: $display"
    echo "loader: $loader  mc: $mc  java: $java_ver"
    echo "sha1: $sha1"
    echo "sha256: $sha256"

    local game_versions_json
    if ! game_versions_json="$(resolve_game_versions "$types_file" "$versions_file" "$mc" "$loader" "$java_ver")"; then
      failed=$((failed + 1))
      continue
    fi

    local meta
    meta="$(build_metadata_json "$display" "$changelog" "$rtype" "$game_versions_json" "$loader")"

    if [ "$DRY_RUN" = "1" ]; then
      echo "dry-run: загрузили бы $name как $display ($rtype)"
      echo "$meta" | jq '{displayName,releaseType,changelogType,gameVersions,relations}'
      uploaded=$((uploaded + 1))
      continue
    fi

    if upload_curseforge_file "$meta" "$path" "$name"; then
      if [ "$CF_UPLOAD_OUTCOME" = "skipped" ]; then
        skipped=$((skipped + 1))
      else
        uploaded=$((uploaded + 1))
      fi
    else
      failed=$((failed + 1))
    fi
  done < <(publish_targets)

  rm -f "$types_file" "$versions_file"
  echo "Итого: загружено $uploaded, пропущено $skipped, ошибок $failed"
  if [ "$failed" -ne 0 ]; then
    return 1
  fi
}

if [[ "${1:-}" == "--self-test" ]]; then
  self_test
  exit
fi
if [[ "${1:-}" == "--release-type" ]]; then
  validate_tag "${2:?нужен тег}"
  curseforge_release_type "$2"
  exit
fi

if [ -z "${TAG:-}" ]; then
  echo "Задайте TAG, например TAG=v1.0.0" >&2
  exit 1
fi
publish_all "$TAG"
