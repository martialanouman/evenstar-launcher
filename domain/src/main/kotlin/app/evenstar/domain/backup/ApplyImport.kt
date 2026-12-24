package app.evenstar.domain.backup

class ApplyImport(private val writer: BackupWriter) {
    suspend operator fun invoke(plan: ImportPlan) = writer.replaceAll(plan.snapshot)
}
