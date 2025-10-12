#!/bin/bash

source ./docker.properties
export ARCH=$(uname -m)
export PROFILE=docker
export HEAD_COMMIT_MESSAGE="local build"
export PREFIX=${IMAGE_PREFIX}

docker_containers=$(docker compose ps -a --format '{{.Name}}')
docker_images=$(docker images --format '{{.Repository}}:{{.Tag}}' | grep 'rangiffler')

case "$1" in
  build)
    if [ -n "$docker_containers" ]; then
      echo "### Stopping and removing containers: $docker_containers ###"
      docker rm -f $docker_containers
    fi

    if [ -n "$docker_images" ]; then
      echo "### Removing images: $docker_images ###"
      docker rmi -f $docker_images
    fi

    echo "### Building backend ###"
    java --version
    bash ./gradlew clean
    bash ./gradlew jibDockerBuild -x :rangiffler-e-2-e-tests:test
    echo "### Building frontend ###"
    docker compose build frontend.rangiffler.dc
    echo "### Rebuild complete. Containers are not started ###"
    ;;

  start)
    if [ -z "$2" ]; then
      echo "### You must specify profile: local | local-all | docker ###"
      exit 1
    fi

    case "$2" in
      local|local-all|docker)
        export COMPOSE_PROFILES=$2
        ;;
      *)
        echo "### Invalid profile: $2 (must be local|local-all|docker) ###"
        exit 1
        ;;
    esac

    if [ -n "$docker_containers" ]; then
      echo "### Stopping and removing containers: $docker_containers ###"
      docker rm -f $docker_containers
    fi

    if [ "$COMPOSE_PROFILES" = "docker" ]; then
      includeTags=""
      browser=""

      while [ $# -gt 0 ]; do
        case "$1" in
          includeTags=*) includeTags="${1#*=}" ;;
          browser=*)     browser="${1#*=}" ;;
          *) echo "### Skipping invalid arg (expect key=value): $1" ;;
        esac
        shift
      done

      [ -n "$includeTags" ] && export INCLUDE_TAGS="$includeTags" || unset INCLUDE_TAGS
      [ -n "$browser" ]     && export BROWSER="$browser"         || unset BROWSER

      echo "### docker args -> BROWSER=${BROWSER:-<unset>}, INCLUDE_TAGS=${INCLUDE_TAGS:-<unset>} ###"
    fi

    echo "### Starting with profile: $COMPOSE_PROFILES ###"
    docker compose up -d
    docker compose ps -a
    ;;

  push)
    echo "### Pushing rangiffler images ###"
    for image in $(docker images --format '{{.Repository}}:{{.Tag}}' | grep rangiffler); do
      echo "Pushing $image"
      docker push "$image" || echo "Warning: Failed to push $image"
    done
    ;;

  pull)
    echo "### Pulling rangiffler images ###"
    grep "image:" docker-compose.yml | \
    awk '{print $2}' | \
    sed "s/\${PREFIX}/$PREFIX/g" | \
    uniq | \
    while read image; do
        echo "Pulling $image"
        docker pull "$image" || echo "Warning: Failed to pull $image"
    done
    echo "### Pulling browser ###"
    docker pull selenoid/vnc_chrome:127.0
    docker pull selenoid/vnc_firefox:125.0
    ;;

  stop)
    echo "### Stopping and removing containers: $docker_containers ###"
    docker rm -f $docker_containers
    ;;

  rm)
    if [ -n "$docker_containers" ]; then
      echo "### Stopping and removing containers: $docker_containers ###"
      docker rm -f $docker_containers
    fi

    if [ -n "$docker_images" ]; then
      echo "### Removing images: $docker_images ###"
      docker rmi -f $docker_images
    fi
    ;;

  *)
    echo "Usage:"
    echo "  $0 build"
    echo "  $0 start local|local-all|docker(optional: includeTags=tagValue browser=browserValue)"
    echo "  $0 push"
    echo "  $0 pull"
    echo "  $0 stop"
    echo "  $0 rm"
    exit 1
    ;;
esac