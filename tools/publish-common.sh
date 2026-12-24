#!/usr/bin/env bash
# Общие хелперы публикации релизных jar на Modrinth и CurseForge.
# Подключается через source; не запускается напрямую.

TAG_RE='^v[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z.]+)?$'

validate_tag() {
  local tag="$1"
  if [[ ! "$tag" =~ $TAG_RE ]]; then
    echo "Ожидался тег vX.Y.Z или vX.Y.Z-rc.1, пришёл: $tag" >&2
    return 1
  fi
}

# Канал релиза по суффиксу тега: release / beta / alpha.
release_channel() {
  local tag="$1"
  local ver="${tag#v}"
  if [[ "$ver" != *-* ]]; then
    printf '%s\n' release
    return
  fi
  local suffix="${ver#*-}"
  local s
  s="$(printf '%s' "$suffix" | tr '[:upper:]' '[:lower:]')"
  if [[ "$s" == *alpha* ]]; then
    printf '%s\n' alpha
  else
    # beta, rc и любой другой суффикс после дефиса
    printf '%s\n' beta
  fi
}

# Печатает строки: <суффикс файла> <mc> <loader> <java>
publish_targets() {
  cat <<'EOF'
1.21.1-fabric 1.21.1 fabric 21
1.21.1-forge 1.21.1 forge 21
1.21.1-neoforge 1.21.1 neoforge 21
1.20.1-forge 1.20.1 forge 17
1.16.5-fabric 1.16.5 fabric 16
EOF
  # Повторная публикация релизов до 1.0.5 использует прежние пять файлов.
  case "${TAG:-}" in
    v1.0.[0-4]|v1.0.[0-4]-*) return 0 ;;
  esac
  cat <<'EOF'
1.20.1-neoforge 1.20.1 neoforge 17
1.16.5-forge 1.16.5 forge 8
EOF
}

json_has_error_duplicate() {
  local file="$1"
  # Типичные ответы площадок при повторной загрузке того же номера или файла.
  if jq -e -r '
    [.. | strings?]
    | map(ascii_downcase)
    | any(test("already exists|duplicate|already been uploaded|file already"))
  ' "$file" >/dev/null 2>&1; then
    return 0
  fi
  grep -qiE 'already exists|duplicate|already been uploaded|file already' "$file" 2>/dev/null
}

ensure_assets() {
  local tag="$1"
  local ver="$2"
  local dist_dir="$3"
  local repo="$4"
  local target_name="$5"
  mkdir -p "$dist_dir"

  local missing=0
  local suffix mc loader java_ver name
  while read -r suffix mc loader java_ver; do
    name="mcfriend-${ver}-${suffix}.jar"
    if [ ! -f "${dist_dir}/${name}" ]; then
      missing=1
    fi
  done < <(publish_targets)

  if [ "$missing" -eq 0 ]; then
    return 0
  fi

  echo "В $dist_dir не все jar, скачиваю ассеты релиза $tag"
  if ! gh release view "$tag" --repo "$repo" >/dev/null 2>&1; then
    echo "Релиза $tag в $repo нет. Ничего не публикую и GitHub-релиз не создаю." >&2
    return 1
  fi
  local draft
  draft="$(gh release view "$tag" --repo "$repo" --json isDraft --jq '.isDraft')"
  if [ "$draft" = "true" ]; then
    echo "Релиз $tag ещё черновик, на $target_name не публикуем." >&2
    return 1
  fi
  gh release download "$tag" --repo "$repo" --dir "$dist_dir" --pattern 'mcfriend-*.jar'
}

load_changelog() {
  local tag="$1"
  local repo="$2"
  if [ -n "${CHANGELOG_FILE:-}" ]; then
    cat "$CHANGELOG_FILE"
    return
  fi
  if gh release view "$tag" --repo "$repo" >/dev/null 2>&1; then
    gh release view "$tag" --repo "$repo" --json body --jq '.body // ""'
    return
  fi
  printf 'Build %s.\n' "$tag"
}
