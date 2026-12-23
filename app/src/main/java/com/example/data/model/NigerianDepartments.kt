package com.example.data.model

data class NigerianDepartment(
    val code: String,
    val name: String,
    val faculty: String,
    val institutionType: InstitutionType = InstitutionType.UNIVERSITY,
)

object NigerianDepartmentsDirectory {
    const val OTHER_LABEL = "Other (Enter Department)"

    val all: List<NigerianDepartment> = listOf(
        // Computing & IT
        NigerianDepartment("CSC", "Computer Science", "Computing & Sciences"),
        NigerianDepartment("SEN", "Software Engineering", "Computing & Sciences"),
        NigerianDepartment("CYB", "Cyber Security", "Computing & Sciences"),
        NigerianDepartment("IT", "Information Technology", "Computing & Sciences"),
        NigerianDepartment("DSC", "Data Science", "Computing & Sciences"),
        NigerianDepartment("IFS", "Information Systems", "Computing & Sciences"),
        NigerianDepartment("COM", "Computer Science (Poly/BUK)", "Computing & Sciences", InstitutionType.POLYTECHNIC),

        // Sciences
        NigerianDepartment("MTH", "Mathematics", "Natural Sciences"),
        NigerianDepartment("STA", "Statistics", "Natural Sciences"),
        NigerianDepartment("PHY", "Physics", "Natural Sciences"),
        NigerianDepartment("CHM", "Chemistry", "Natural Sciences"),
        NigerianDepartment("ICH", "Industrial Chemistry", "Natural Sciences"),
        NigerianDepartment("BCH", "Biochemistry", "Natural Sciences"),
        NigerianDepartment("MCB", "Microbiology", "Natural Sciences"),
        NigerianDepartment("BIO", "Biology", "Natural Sciences"),
        NigerianDepartment("BOT", "Botany", "Natural Sciences"),
        NigerianDepartment("ZOO", "Zoology", "Natural Sciences"),
        NigerianDepartment("GEO", "Geology", "Natural Sciences"),
        NigerianDepartment("BTC", "Biotechnology", "Natural Sciences"),
        NigerianDepartment("SLT", "Science Laboratory Technology", "Applied Sciences", InstitutionType.POLYTECHNIC),
        NigerianDepartment("ENV", "Environmental Science", "Environmental Sciences"),

        // Social Sciences
        NigerianDepartment("SOC", "Sociology", "Social Sciences"),
        NigerianDepartment("POL", "Political Science", "Social Sciences"),
        NigerianDepartment("ECO", "Economics", "Social Sciences"),
        NigerianDepartment("MAS", "Mass Communication", "Social Sciences"),
        NigerianDepartment("GEG", "Geography", "Social Sciences"),
        NigerianDepartment("PSY", "Psychology", "Social Sciences"),
        NigerianDepartment("IRS", "International Relations", "Social Sciences"),
        NigerianDepartment("CRM", "Criminology & Security Studies", "Social Sciences"),
        NigerianDepartment("DVS", "Development Studies", "Social Sciences"),
        NigerianDepartment("LIS", "Library & Information Science", "Social Sciences"),

        // Management Sciences
        NigerianDepartment("ACC", "Accounting / Accountancy", "Management Sciences"),
        NigerianDepartment("BUS", "Business Administration", "Management Sciences"),
        NigerianDepartment("PUB", "Public Administration", "Management Sciences"),
        NigerianDepartment("BNK", "Banking & Finance", "Management Sciences"),
        NigerianDepartment("MKT", "Marketing", "Management Sciences"),
        NigerianDepartment("ENT", "Entrepreneurship", "Management Sciences"),
        NigerianDepartment("HRM", "Human Resource Management", "Management Sciences"),
        NigerianDepartment("INS", "Insurance", "Management Sciences"),
        NigerianDepartment("TAX", "Taxation", "Management Sciences"),
        NigerianDepartment("OTM", "Office Technology & Management", "Management Sciences", InstitutionType.POLYTECHNIC),

        // Arts & Humanities
        NigerianDepartment("ENG", "English Language", "Arts & Humanities"),
        NigerianDepartment("LIT", "English & Literary Studies", "Arts & Humanities"),
        NigerianDepartment("HIS", "History & International Studies", "Arts & Humanities"),
        NigerianDepartment("ARA", "Arabic Studies", "Arts & Humanities"),
        NigerianDepartment("ISL", "Islamic Studies", "Arts & Humanities"),
        NigerianDepartment("CRS", "Christian Religious Studies", "Arts & Humanities"),
        NigerianDepartment("HAU", "Hausa Language", "Arts & Humanities"),
        NigerianDepartment("YOR", "Yoruba Language", "Arts & Humanities"),
        NigerianDepartment("IGB", "Igbo Language", "Arts & Humanities"),
        NigerianDepartment("FRE", "French", "Arts & Humanities"),
        NigerianDepartment("LIN", "Linguistics", "Arts & Humanities"),
        NigerianDepartment("PHI", "Philosophy", "Arts & Humanities"),
        NigerianDepartment("THA", "Theatre & Performing Arts", "Arts & Humanities"),
        NigerianDepartment("FAA", "Fine & Applied Arts", "Arts & Humanities"),

        // Engineering & Technology
        NigerianDepartment("CEG", "Civil Engineering", "Engineering"),
        NigerianDepartment("EEE", "Electrical & Electronics Engineering", "Engineering"),
        NigerianDepartment("MEC", "Mechanical Engineering", "Engineering"),
        NigerianDepartment("CPE", "Computer Engineering", "Engineering"),
        NigerianDepartment("CHE", "Chemical Engineering", "Engineering"),
        NigerianDepartment("PET", "Petroleum & Gas Engineering", "Engineering"),
        NigerianDepartment("AGE", "Agricultural & Bioresources Eng.", "Engineering"),
        NigerianDepartment("MTR", "Mechatronics Engineering", "Engineering"),
        NigerianDepartment("MME", "Metallurgical & Materials Eng.", "Engineering"),
        NigerianDepartment("TCE", "Telecommunications Engineering", "Engineering"),
        NigerianDepartment("ARC", "Architecture", "Environmental Sciences"),
        NigerianDepartment("BLD", "Building Technology", "Environmental Sciences"),
        NigerianDepartment("EST", "Estate Management", "Environmental Sciences"),
        NigerianDepartment("QSV", "Quantity Surveying", "Environmental Sciences"),
        NigerianDepartment("SGI", "Surveying & Geoinformatics", "Environmental Sciences"),
        NigerianDepartment("URP", "Urban & Regional Planning", "Environmental Sciences"),

        // Law
        NigerianDepartment("LAW", "Common Law", "Law"),
        NigerianDepartment("SHL", "Sharia / Islamic Law", "Law"),

        // Medicine & Health Sciences
        NigerianDepartment("MBBS", "Medicine & Surgery", "Medicine & Health"),
        NigerianDepartment("NUR", "Nursing Science", "Medicine & Health"),
        NigerianDepartment("PHM", "Pharmacy", "Medicine & Health"),
        NigerianDepartment("MLS", "Medical Laboratory Science", "Medicine & Health"),
        NigerianDepartment("ANA", "Anatomy", "Medicine & Health"),
        NigerianDepartment("PHS", "Physiology", "Medicine & Health"),
        NigerianDepartment("RAD", "Radiography", "Medicine & Health"),
        NigerianDepartment("PHT", "Physiotherapy", "Medicine & Health"),
        NigerianDepartment("PUH", "Public Health", "Medicine & Health"),
        NigerianDepartment("BDS", "Dentistry", "Medicine & Health"),
        NigerianDepartment("OPT", "Optometry", "Medicine & Health"),
        NigerianDepartment("NUD", "Nutrition & Dietetics", "Medicine & Health"),
        NigerianDepartment("CHEW", "Community Health", "Medicine & Health", InstitutionType.MONOTECHNIC),

        // Agriculture
        NigerianDepartment("AGR", "Agriculture / Agronomy", "Agriculture"),
        NigerianDepartment("AEC", "Agricultural Economics & Extension", "Agriculture"),
        NigerianDepartment("ANS", "Animal Science", "Agriculture"),
        NigerianDepartment("CPS", "Crop Production & Protection", "Agriculture"),
        NigerianDepartment("FST", "Food Science & Technology", "Agriculture"),
        NigerianDepartment("FSH", "Fisheries & Aquaculture", "Agriculture"),
        NigerianDepartment("FOR", "Forestry & Wildlife", "Agriculture"),
        NigerianDepartment("SSC", "Soil Science", "Agriculture"),
        NigerianDepartment("VTM", "Veterinary Medicine", "Agriculture"),

        // Education & COE
        NigerianDepartment("EDU", "Education (General)", "Education"),
        NigerianDepartment("SED", "Science Education", "Education"),
        NigerianDepartment("BED", "Business Education", "Education"),
        NigerianDepartment("GDC", "Guidance & Counselling", "Education"),
        NigerianDepartment("EM", "Educational Management", "Education"),
        NigerianDepartment("PED", "Primary Education Studies", "Education", InstitutionType.COLLEGE_OF_EDUCATION),
        NigerianDepartment("ECC", "Early Childhood Care & Education", "Education", InstitutionType.COLLEGE_OF_EDUCATION),
        NigerianDepartment("SPE", "Special Education", "Education", InstitutionType.COLLEGE_OF_EDUCATION),
        NigerianDepartment("PHE", "Physical & Health Education", "Education"),
        NigerianDepartment("TED", "Technical & Vocational Education", "Education"),
        NigerianDepartment("HME", "Home Economics", "Education"),
    )

    fun codeFromCustomName(name: String): String {
        val clean = name.trim().uppercase().replace(Regex("[^A-Z0-9 ]"), "")
        if (clean.isBlank()) return "OTH"
        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val rawCode = when {
            words.size >= 3 -> words.take(3).joinToString("") { it.take(1) }
            words.size == 2 -> words[0].take(2) + words[1].take(2)
            else -> words[0].take(4)
        }
        return RegNumberUtils.normalizeDeptCode(rawCode).ifBlank { "OTH" }
    }
}
