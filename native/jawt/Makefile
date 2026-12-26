JAVA_HOME ?= $(shell dirname $$(dirname $$(readlink -f $$(which javac))))

PREFIX ?= /usr/local
LIBDIR = $(PREFIX)/lib

CC = gcc
TARGET = liba2wm_jawt.so
SOURCE = window_handle.c

CFLAGS = -fPIC -shared \
    -I$(JAVA_HOME)/include \
    -I$(JAVA_HOME)/include/linux

LDFLAGS = -L$(JAVA_HOME)/lib -ljawt

all:
	$(CC) $(CFLAGS) $(SOURCE) -o $(TARGET) $(LDFLAGS)

install: all
	install -d $(DESTDIR)$(LIBDIR)
	install -m 755 $(TARGET) $(DESTDIR)$(LIBDIR)/$(TARGET)
	ldconfig

uninstall:
	rm -f $(DESTDIR)$(LIBDIR)/$(TARGET)
	ldconfig

clean:
	rm -f $(TARGET)

.PHONY: all install uninstall clean
