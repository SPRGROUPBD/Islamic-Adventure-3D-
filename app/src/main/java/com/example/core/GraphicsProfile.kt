package com.example.core

enum class GraphicsProfile(val labelEn: String, val labelBn: String, val targetFps: Int) {
    LOW("Low (30 FPS Battery)", "লো (৩০ এফপিএস ব্যাটারি)", 30),
    MEDIUM("Medium (Balanced)", "মিডিয়াম (সুষম)", 45),
    HIGH("High (60 FPS Rich)", "হাই (৬০ এফপিএস সমৃদ্ধ)", 60)
}
