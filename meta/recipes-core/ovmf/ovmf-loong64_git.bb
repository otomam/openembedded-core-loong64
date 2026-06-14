SUMMARY = "OVMF - UEFI firmware for Qemu and KVM"
DESCRIPTION = "OVMF is an EDK II based project to enable UEFI support for \
Virtual Machines. OVMF contains sample UEFI firmware for QEMU and KVM"
HOMEPAGE = "https://github.com/tianocore/tianocore.github.io/wiki/OVMF"
LICENSE = "BSD-2-Clause-Patent"
LICENSE:class-target = "${@bb.utils.contains('PACKAGECONFIG', 'secureboot', 'BSD-2-Clause-Patent & OpenSSL', 'BSD-2-Clause-Patent', d)}"
LIC_FILES_CHKSUM = "file://OvmfPkg/License.txt;md5=06357ddc23f46577c2aeaeaf7b776d65"

# Enabling Secure Boot adds a dependency on OpenSSL and implies
# compiling OVMF twice, so it is disabled by default. Distros
# may change that default.
PACKAGECONFIG ??= "${@bb.utils.contains_any('MACHINE_FEATURES', 'tpm tpm2', 'tpm', '', d)}"
PACKAGECONFIG[debug] = ",,,"
PACKAGECONFIG[secureboot] = ",,,"
PACKAGECONFIG[tpm] = "-D TPM_ENABLE=TRUE,-D TPM_ENABLE=FALSE,,"

SRC_URI = "gitsm://github.com/tianocore/edk2.git;branch=master;protocol=https;tag=${PV} \
           "

PV = "edk2-stable202605"
SRCREV = "b03a21a63e3bd001f52c527e5a57feddb53a690b"
UPSTREAM_CHECK_GITTAGREGEX = "(?P<pver>edk2-stable.*)"

inherit deploy

PARALLEL_MAKE = ""

DEPENDS = "nasm-native acpica-native ovmf-loong64-native util-linux-native"
DEPENDS:append:toolchain-clang = " lld-native"

EDK_TOOLS_DIR = "edk2_basetools"

# OVMF has trouble building with the default optimization of -O2.
BUILD_OPTIMIZATION = ""

COMPATIBLE_HOST:class-target = '(loongarch64).*'

OVMF_BUILD_TYPE = "${@bb.utils.contains('PACKAGECONFIG', 'debug', 'DEBUG', 'RELEASE', d)}"

do_compile:class-native() {
    oe_runmake -C ${S}/BaseTools
}

TARGET_TOOLS ?= "GCC"
TARGET_TOOLS:toolchain-clang = "CLANGDWARF"

do_compile:class-target() {
    export EDK_TOOLS_PATH=${STAGING_BINDIR_NATIVE}/${EDK_TOOLS_DIR}/BaseTools
    export GCC_LOONGARCH64_PREFIX="${HOST_PREFIX}"
    OVMF_ARCH="LOONGARCH64"
    PLATFORMFILE="OvmfPkg/LoongArchVirt/LoongArchVirtQemu.dsc"

    source ${S}/edksetup.sh BaseTools
    build -b ${OVMF_BUILD_TYPE} -t ${TARGET_TOOLS} -a ${OVMF_ARCH} -p ${PLATFORMFILE}
}

do_install:class-native() {
    install -d ${D}/${bindir}/edk2_basetools
    find ${S}/BaseTools -name \*.pyc -exec rm -rf \{\} \;
    cp -r ${S}/BaseTools ${D}/${bindir}/${EDK_TOOLS_DIR}
}

do_deploy() {
}
do_deploy:class-target() {
    install ${S}/Build/LoongArchVirtQemu/RELEASE_GCC/FV/QEMU_EFI.fd ${DEPLOYDIR}/QEMU_EFI.fd
    install ${S}/Build/LoongArchVirtQemu/RELEASE_GCC/FV/QEMU_VARS.fd ${DEPLOYDIR}/QEMU_VARS.fd
}
addtask do_deploy after do_compile before do_build

BBCLASSEXTEND = "native"
