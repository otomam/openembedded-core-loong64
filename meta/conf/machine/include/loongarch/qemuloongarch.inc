require conf/machine/include/qemu.inc
require conf/machine/include/loongarch/tune-loongarch.inc

MACHINE_FEATURES = "screen keyboard ext2 ext3 serial"

KERNEL_IMAGETYPE = "vmlinux.efi"
KERNEL_IMAGETYPES += "vmlinux.efi"
KEEPUIMAGE = "no"

SERIAL_CONSOLES ?= "115200;ttyS0"

IMAGE_FSTYPES += "ext4"

WKS_FILE ?= "qemuloongarch.wks"

MACHINE_EXTRA_RRECOMMENDS += " kernel-modules"

# qemuboot options
QB_MACHINE = "-machine virt"
QB_CPU = "-cpu la464"
QB_SMP = "-smp 2"
QB_MEM = "-m 2048"
QB_DEFAULT_KERNEL = "vmlinux.efi"
QB_DEFAULT_BIOS = "QEMU_EFI.fd"
QB_KERNEL_CMDLINE_APPEND += " console=tty0"
QB_TAP_OPT = "-netdev tap,id=net0,ifname=@TAP@,script=no,downscript=no"
QB_NETWORK_DEVICE = "-device virtio-net-pci,netdev=net0,mac=@MAC@"
QB_ROOTFS_OPT = "-drive id=disk0,file=@ROOTFS@,if=none,format=raw -device virtio-blk-pci,drive=disk0"
QB_SERIAL_OPT = "-device virtio-serial-pci -chardev null,id=virtcon -device virtconsole,chardev=virtcon"
QB_TCPSERIAL_OPT = " -device virtio-serial-pci -chardev socket,id=virtcon,port=@PORT@,host=127.0.0.1,nodelay=on -device virtconsole,chardev=virtcon"
QB_GRAPHICS = "-device virtio-gpu-pci"
QB_OPT_APPEND = "-device qemu-xhci -device usb-tablet -device usb-kbd -device usb-mouse"
