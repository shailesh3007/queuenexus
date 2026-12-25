FROM container-registry.oracle.com/mysql/community-server@sha256:c01dbe11c31f1a0c417eac202afbfba98b2a6fdbfd023eabe4f50c326f1ff55c

RUN microdnf upgrade -y \
    krb5-libs \
    openssl-libs \
    curl \
    libcurl \
    sqlite-libs \
    libxml2 \
    glibc \
    glibc-common \
    glibc-minimal-langpack \
    libzstd \
    libblkid \
    libmount \
    libsmartcols \
    libuuid \
    shadow-utils \
    && microdnf clean all

RUN rpm -e mysql-shell

RUN microdnf upgrade -y \
    glib2 \
    gnupg2 \
    gnutls \
    libgcc \
    libstdc++ \
    libmodulemd \
    rpm \
    rpm-libs \
    xz-libs \
    && microdnf clean all

RUN test "$(rpm -q mysql-community-server-minimal)" = \
    "mysql-community-server-minimal-8.4.13.1-1.el9.x86_64" \
    && ! rpm -q mysql-shell \
    && command -v mysqld \
    && command -v mysql \
    && command -v mysqldump \
    && command -v mysqladmin

COPY expected-packages.txt /tmp/qn-expected-packages.txt

RUN set -eu; \
    rpm -qa | sort > /tmp/qn-installed-packages.txt; \
    while IFS= read -r package; do \
      grep -Fx "$package" /tmp/qn-installed-packages.txt; \
    done < /tmp/qn-expected-packages.txt; \
    rm -f /tmp/qn-expected-packages.txt /tmp/qn-installed-packages.txt
