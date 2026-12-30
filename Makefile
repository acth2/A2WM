JAVA_HOME ?= $(shell dirname $$(dirname $$(readlink -f $$(which javac))))

PREFIX ?= /usr/local
BINDIR = $(PREFIX)/bin
LIBDIR = $(PREFIX)/lib/a2wm
DATADIR = $(PREFIX)/share/a2wm

JAVAC = $(JAVA_HOME)/bin/javac
JAR = $(JAVA_HOME)/bin/jar
CC = gcc

JAVA_SOURCES = $(shell find src -name "*.java")
LIBS = $(shell find lib -name "*.jar" | paste -sd:)

NATIVE_SOURCE = native/jawt/window_handle.c
NATIVE_TARGET = liba2wm_jawt.so

JAR_TARGET = build/A2WM.jar

WRAPPER_SOURCE = scripts/a2wm.in
WRAPPER_TARGET = build/a2wm

all: java native wrapper

build:
	mkdir -p build

java: build
	rm -rf build/classes
	mkdir -p build/classes
	$(JAVAC) -cp "$(LIBS)" -d build/classes $(JAVA_SOURCES)
	$(JAR) cfe $(JAR_TARGET) fr.acth2.a2wm.Main -C build/classes .

native: build
	$(CC) -fPIC -shared \
		-I$(JAVA_HOME)/include \
		-I$(JAVA_HOME)/include/linux \
		-L$(JAVA_HOME)/lib \
		$(NATIVE_SOURCE) \
		-o build/$(NATIVE_TARGET) \
		-ljawt \
		-Wl,-rpath,$(JAVA_HOME)/lib

wrapper: build
	sed 's|@PREFIX@|$(PREFIX)|g' $(WRAPPER_SOURCE) > $(WRAPPER_TARGET)
	chmod 755 $(WRAPPER_TARGET)

install: all
	install -d $(DESTDIR)$(BINDIR)
	install -d $(DESTDIR)$(LIBDIR)
	install -d $(DESTDIR)$(DATADIR)/lib
	install -m 755 build/A2WM.jar $(DESTDIR)$(DATADIR)/
	install -m 755 build/$(NATIVE_TARGET) $(DESTDIR)$(LIBDIR)/
	install -m 644 lib/*.jar $(DESTDIR)$(DATADIR)/lib/
	install -m 755 build/a2wm $(DESTDIR)$(BINDIR)/a2wm

uninstall:
	rm -f $(DESTDIR)$(BINDIR)/a2wm
	rm -rf $(DESTDIR)$(LIBDIR)
	rm -rf $(DESTDIR)$(DATADIR)

clean:
	rm -rf build

.PHONY: all java native wrapper install uninstall clean