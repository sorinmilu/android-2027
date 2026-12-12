.PHONY: all clean realclean build-install help

help:
	@echo "Ținte:"
	@echo "  make clean          — gradle clean în fiecare proiect (01–09)"
	@echo "  make realclean      — clean + ștergerea directoarelor .gradle din fiecare proiect"
	@echo "  make all            — alias pentru build-install"
	@echo "  make build-install  — assembleDebug + adb install -r pe singurul dispozitiv conectat"

all: build-install

clean:
	@bash scripts/clean-all.sh

realclean:
	@bash scripts/realclean-all.sh

build-install:
	@bash scripts/build-install-all.sh
