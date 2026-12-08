# Fachada local del monorepo comunitario (Alexendros/clienteafirma).
# Contrato Maven P0 + capa Autofirma-2026 (vectores, gates, packaging).

COMMUNITY_SCRIPTS := $(wildcard scripts/*.sh scripts/interop/*.sh)

.PHONY: help lint quality test test-sdd test-sdd-ui-keystores test-sdd-mozilla \
	test-sdd-simple test-community smoke build validate \
	review360 review360-r2 remediation360 security-material test-crypto test-accessibility \
	interop-ci interop-local interop-selftest

help:
	@printf '%s\n' \
	  'make lint              contract checks (Propósito, LICENSE, POM)' \
	  'make quality           lint + bash -n + shellcheck on scripts/*.sh' \
	  'make test              mvn test (core + crypto + SDD keystores + canal local T8/SDD)' \
	  'make test-sdd          ensayos SDD P02–P08 (identidad, canal, perfiles, UI)' \
	  'make test-community    invariantes capa comunitaria (vectores, docs)' \
	  'make smoke             inventario fork + smoke comunitario' \
	  'make build             package afirma-core (+deps)' \
	  'make validate          lint + quality + test + test-community + smoke' \
	  'make review360         verify CODE-REVIEW-360 findings' \
	  'make review360-r2      verify CODE-REVIEW-360-R2 findings' \
	  'make remediation360    verify post-audit mitigations' \
	  'make security-material detecta PFX operativos y contraseñas literales' \
	  'make interop-ci        T3b A: canal TLS + navegadores + DSS (requiere docker/playwright)' \
	  'make interop-local     T3b B: interop con tu .p12 real (por defecto certificadoFNMT.p12)'

lint:
	bash scripts/ci/check-contract.sh

quality: lint
	@for f in $(COMMUNITY_SCRIPTS); do bash -n $$f && echo "OK $$f"; done
	@if command -v shellcheck >/dev/null 2>&1; then \
		shellcheck -S error -x $(COMMUNITY_SCRIPTS); \
	else \
		echo "shellcheck no instalado; omitido (CI lo instala)"; \
	fi

# afirma-keystores-mozilla entra en env-dev; afirma-ui-core-jse-keystores exige -Denv=install.
TEST_MODULES := afirma-core,afirma-core-keystores,afirma-core-massive,afirma-crypto-batch-client,afirma-crypto-cades,afirma-crypto-cades-multi,afirma-crypto-cadestri-client,afirma-crypto-cipher2,afirma-crypto-cms,afirma-crypto-core-pkcs7,afirma-crypto-core-pkcs7-tsp,afirma-crypto-core-xml,afirma-crypto-odf,afirma-crypto-ooxml,afirma-crypto-padestri-client,afirma-crypto-pdf,afirma-crypto-pdf-common,afirma-crypto-validation,afirma-crypto-xades,afirma-crypto-xadestri-client,afirma-crypto-xmlsignature,afirma-keystores-mozilla

# Ensayos SDD que el filtro de afirma-simple debe conservar en CI (P02–P08 / canal).
SDD_SIMPLE_TESTS := HttpChannelIntegrationTest,WebSocketChannelIntegrationTest,StrictSslChecksPreferenceTest,FragmentIsolationTest,ProtocolVersionRetentionTest,DocumentSignOutcomeTest,LookAndFeelManagerThemeCommandTest
SDD_UI_KEYSTORE_TESTS := OmittedRowSelectionTest,CertificateSearchFilterTest

# P02 selector UI (módulo solo en env-install / autofirma).
test-sdd-ui-keystores:
	mvn -B -Denv=install -pl afirma-ui-core-jse-keystores -am \
		-Dtest='$(SDD_UI_KEYSTORE_TESTS)' \
		-Dsurefire.failIfNoSpecifiedTests=false test

test-sdd-mozilla:
	mvn -B -pl afirma-keystores-mozilla -am \
		-Dtest='FirefoxProfilePathDiscoveryTest' \
		-Dsurefire.failIfNoSpecifiedTests=false test

# Canal local real (T8) + ensayos SDD de afirma-simple (perfil env-install).
test-sdd-simple:
	mvn -B -Denv=install -pl afirma-simple -am \
		-Dtest='$(SDD_SIMPLE_TESTS)' \
		-Dsurefire.failIfNoSpecifiedTests=false test

test-sdd: test-sdd-ui-keystores test-sdd-mozilla test-sdd-simple

test:
	mvn -B -pl $(TEST_MODULES) -am test
	mvn -B -pl afirma-core jacoco:report
	mkdir -p dist/jacoco-afirma-core
	cp -a afirma-core/target/site/jacoco/. dist/jacoco-afirma-core/
	$(MAKE) test-sdd-ui-keystores
	$(MAKE) test-sdd-simple

test-crypto:
	cd tests/validation-harness && mvn -B test

test-accessibility:
	@if command -v pytest >/dev/null 2>&1 && command -v python3 >/dev/null 2>&1; then \
		cd tests/accessibility && python3 -m pytest src/test/python/orca_test_suite.py::TestAccessibilityCodeVerification -v; \
	else \
		echo "pytest/python3 not available; skipping accessibility code verification (run in CI)"; \
	fi

test-community:
	bash scripts/ci-community-test.sh

smoke:
	bash scripts/ci/smoke.sh
	bash scripts/ci-smoke.sh

build:
	mvn -B -pl afirma-core -am package -DskipTests

validate: lint quality test test-community smoke

validate-full: validate test-crypto test-accessibility

review360:
	bash scripts/verify-code-review-360.sh

review360-r2:
	bash scripts/verify-code-review-360-r2.sh

remediation360:
	bash scripts/verify-remediation-360.sh

security-material:
	bash scripts/ci/test-detect-crypto-material.sh
	bash scripts/ci/detect-crypto-material.sh

# T3b · autotest de los scripts de interoperabilidad (sin red ni docker)
interop-selftest:
	bash scripts/ci/test-interop-scripts.sh

# T3b · interoperabilidad automatizada (parte A: CI)
interop-ci:
	bash scripts/interop/gen-test-certs.sh
	bash scripts/interop/tls-probe.sh
	@command -v node >/dev/null 2>&1 && [ -d node_modules/playwright ] \
		&& INTEROP_OUT=interop-local node scripts/interop/browser-interop.mjs \
		|| echo "Playwright no instalado; A2 se ejecuta en CI"

# T3b · interoperabilidad local con el .p12 del operador (parte B)
# La contrasena se pide por TTY; nunca se pasa por argumento ni se escribe en disco.
interop-local:
	bash scripts/interop/prueba-local.sh $(if $(P12),"$(P12)",)
