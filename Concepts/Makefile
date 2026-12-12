.PHONY: clean realclean build-install help

help:
	@echo "Ținte:"
	@echo "  make clean          — gradle clean în fiecare concept (01–17)"
	@echo "  make realclean      — clean + ștergerea directoarelor .gradle din fiecare concept"
	@echo "  make build-install  — assembleDebug + adb install -r pe singurul dispozitiv conectat"

clean:
	@bash scripts/clean-all.sh

realclean:
	@bash scripts/realclean-all.sh

build-install:
	@bash scripts/build-install-all.sh