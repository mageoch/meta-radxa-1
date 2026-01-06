DEFAULT_PREFERENCE = "1"

DESCRIPTION = "Radxa E20C U-Boot"
LIC_FILES_CHKSUM = "file://Licenses/README;md5=a2c678cfd4a4d97135585cad908541c6"

include u-boot-rockpi.inc

COMPATIBLE_MACHINE = "(rk3528)"

# Add dependency on radxa-binary-loader to ensure BL31 and DDR blobs are deployed
# before U-Boot compilation
DEPENDS += "radxa-binary-loader python3-native python3-pyelftools-native"
do_compile[depends] += "radxa-binary-loader:do_deploy"

SRC_URI = " \
	git://github.com/radxa/u-boot.git;branch=stable-5.10-rock5; \
	file://0001-Use-local-command.h-file-instead-of-system-file.patch \
	file://${MACHINE}/boot.cmd \
	file://${MACHINE}/uEnv.txt \
"

SRCREV = "8b4ecf0859a188a9de2017db7d5fccc90928318e"

# Rockchip loader binary names
RK_IDBLOCK_IMG = "idblock.img"
RK_LOADER_BIN = "loader.bin"

do_configure_prepend() {
	# Copy rkbin files to where make.sh expects them
	mkdir -p ${S}/../rkbin
	cp -r ${DEPLOY_DIR_IMAGE}/radxa-binary/* ${S}/../rkbin/ || true
}

do_compile_append () {
	cd ${B}

	# Copy necessary build scripts
	for d in make.sh scripts arch/arm/mach-rockchip; do
		cp -rT ${S}/${d} ${d} 2>/dev/null || true
	done

	# Create idbloader.img combining TPL/SPL with DDR blob
	if [ -f ${B}/spl/u-boot-spl.bin ]; then
		${B}/tools/mkimage -n rk3528 -T rksd -d ${DEPLOY_DIR_IMAGE}/radxa-binary/ddr.bin:${B}/spl/u-boot-spl.bin ${B}/idbloader.img
	fi

	# Create u-boot.itb if it doesn't exist (FIT image with ATF)
	if [ ! -f ${B}/u-boot.itb ] && [ -f ${B}/u-boot-nodtb.bin ]; then
		# Simple deployment: just use u-boot.bin
		bbnote "u-boot.itb not found, using u-boot.bin directly"
	fi
}

UBOOT_DEPLOY_DIR = "${DEPLOYDIR}/u-boot-radxa-e20c"

do_deploy_append() {
	# Deploy to a subdirectory to avoid conflicts with other recipes
	install -d ${UBOOT_DEPLOY_DIR}

	# Deploy idbloader
	if [ -f ${B}/idbloader.img ]; then
		install -D -m 644 ${B}/idbloader.img ${UBOOT_DEPLOY_DIR}/idbloader.img
	fi

	# Deploy u-boot.itb or u-boot.bin
	if [ -f ${B}/u-boot.itb ]; then
		install -D -m 644 ${B}/u-boot.itb ${UBOOT_DEPLOY_DIR}/u-boot.itb
	elif [ -f ${B}/u-boot.bin ]; then
		install -D -m 644 ${B}/u-boot.bin ${UBOOT_DEPLOY_DIR}/u-boot.bin
	fi
}
