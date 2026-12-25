#!/bin/sh
# Сборка WAR для WildFly.
#   sh build.sh jakarta /путь/к/jakarta.servlet-api.jar    # WildFly 27 и новее
#   sh build.sh javax   /путь/к/javax.servlet-api.jar      # WildFly 26 и старше
# Нужен JDK (javac и jar). Jar с Servlet API лежит в самом WildFly, найти его можно так:
#   find $JBOSS_HOME -name '*servlet-api*.jar'
set -e
cd "$(dirname "$0")"

KIND="$1"
API="$2"
if [ -z "$KIND" ] || [ -z "$API" ]; then
  echo "Использование: sh build.sh jakarta|javax /путь/к/servlet-api.jar"
  exit 1
fi

OUT="build/$KIND"
rm -rf "$OUT"
mkdir -p "$OUT/src" "$OUT/war/WEB-INF/classes"

cp src/lab3/*.java "$OUT/src/"
cp -r webapp/* "$OUT/war/"

if [ "$KIND" = "javax" ]; then
  # старые серверы: пакеты javax.servlet вместо jakarta.servlet и другая версия web.xml
  sed -i.bak 's/jakarta\.servlet/javax.servlet/g' "$OUT"/src/*.java
  rm -f "$OUT"/src/*.bak
  cp webapp-templates/web-javax.xml "$OUT/war/WEB-INF/web.xml"
fi

# JAVAC_OPTS позволяет выбрать версию байт-кода, например: JAVAC_OPTS="-source 11 -target 11"
javac $JAVAC_OPTS -encoding UTF-8 -cp "$API" -d "$OUT/war/WEB-INF/classes" "$OUT"/src/*.java
(cd "$OUT/war" && jar cf "../../../lab3-$KIND.war" .)
echo "Готово: lab3-$KIND.war"
