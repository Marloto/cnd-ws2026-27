FROM alpine AS build
RUN apk add --update-cache cmake build-base \
  && rm -rf /var/cache/apk/*
WORKDIR /app
COPY . ./
RUN mkdir build && cd build && cmake .. && make all
 


FROM alpine
RUN apk add --update-cache libstdc++ \
  && rm -rf /var/cache/apk/*
WORKDIR /root
COPY --from=build /app/build/cmake_hello ./app
CMD ["./app"]