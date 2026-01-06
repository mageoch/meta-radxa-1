HOMEPAGE = "https://github.com/radxa/u-boot"
SECTION = "bootloaders"
DEPENDS += "flex-native bison-native"

LICENSE = "GPLv2+"
LIC_FILES_CHKSUM = "file://Licenses/README;md5=a2c678cfd4a4d97135585cad908541c6"
PE = "1"

SRC_URI = " \
	git://github.com/radxa/u-boot.git;branch=stable-5.10-rock5; \
	file://0001-Use-local-command.h-file-instead-of-system-file.patch \
"
SRCREV = "8b4ecf0859a188a9de2017db7d5fccc90928318e"

S = "${WORKDIR}/git"
