package com.example.justplanner.util

import androidx.core.content.FileProvider

/**
 * Own FileProvider subclass for the ported JustPlanner PDF/JSON exports. A subclass is needed because the merged
 * manifest cannot declare androidx.core.content.FileProvider twice (the :planner module already has
 * PlannerFileProvider). Authority: ${applicationId}.justplanner.fileprovider (see PdfAndBackupExporter.kt).
 */
class JustPlannerFileProvider : FileProvider()
