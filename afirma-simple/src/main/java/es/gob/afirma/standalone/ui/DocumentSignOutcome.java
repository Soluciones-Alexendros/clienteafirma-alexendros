package es.gob.afirma.standalone.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * P07: resultado de firma por documento (no solo agregado de lote).
 */
public final class DocumentSignOutcome {

	public enum Status {
		SUCCESS,
		CANCELLED,
		ERROR
	}

	private final String documentId;
	private final Status status;
	private final String detail;

	public DocumentSignOutcome(final String documentId, final Status status, final String detail) {
		this.documentId = Objects.requireNonNull(documentId, "documentId"); //$NON-NLS-1$
		this.status = Objects.requireNonNull(status, "status"); //$NON-NLS-1$
		this.detail = detail;
	}

	public String getDocumentId() {
		return this.documentId;
	}

	public Status getStatus() {
		return this.status;
	}

	public String getDetail() {
		return this.detail;
	}

	public boolean isSuccess() {
		return this.status == Status.SUCCESS;
	}

	/** Acumulador ordenado de resultados por documento. */
	public static final class Report {
		private final List<DocumentSignOutcome> outcomes = new ArrayList<>();

		public void add(final DocumentSignOutcome outcome) {
			this.outcomes.add(Objects.requireNonNull(outcome));
		}

		public List<DocumentSignOutcome> getOutcomes() {
			return Collections.unmodifiableList(this.outcomes);
		}

		public boolean hasAnySuccess() {
			return successCount() > 0;
		}

		public int successCount() {
			int n = 0;
			for (final DocumentSignOutcome outcome : this.outcomes) {
				if (outcome.isSuccess()) {
					n++;
				}
			}
			return n;
		}
	}
}
