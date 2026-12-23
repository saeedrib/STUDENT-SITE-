package com.example.data.model

import java.util.Locale

data class ParsedRegInfo(
    val schoolName: String,
    val institutionType: String,
    val formatLabel: String,
    val facultyCode: String = "",
    val departmentCode: String = "",
    val departmentHint: String = "",
    val admissionYear: String = "",
    val entryMode: String = "",
    val serialNumber: String = "",
    val confidenceNote: String = "",
    val inferredLevel: String = "",
)

object RegFormatEngine {

    const val CURRENT_ACADEMIC_YEAR = 2026

    private val facultyLabels = mapOf(
        "FSS" to "Faculty of Social Sciences",
        "FSC" to "Faculty of Sciences",
        "FMS" to "Faculty of Management Sciences",
        "FED" to "Faculty of Education",
        "FAR" to "Faculty of Arts",
        "FAH" to "Faculty of Arts & Humanities",
        "FAG" to "Faculty of Agriculture",
        "FLW" to "Faculty of Law",
        "FEN" to "Faculty of Engineering",
        "FET" to "Faculty of Engineering & Tech",
        "FCT" to "Faculty of Computing",
        "FOC" to "Faculty of Computing",
        "BMS" to "Basic Medical Sciences",
        "FHS" to "Faculty of Health Sciences",
        "FES" to "Faculty of Environmental Sciences",
        "FVM" to "Faculty of Veterinary Medicine",
        "FPH" to "Faculty of Pharmaceutical Sciences",
        "FCS" to "Faculty of Clinical Sciences",
        "SMS" to "Social & Management Sciences",
        "SCI" to "Faculty of Science",
        "CST" to "College of Science & Technology",
    )

    private val deptHints = mapOf(
        "SOC" to "Sociology", "ENG" to "English", "LIT" to "English & Literary Studies",
        "POL" to "Political Science", "ECO" to "Economics", "CSC" to "Computer Science",
        "COM" to "Computer Science", "CS" to "Computer Science", "SEN" to "Software Engineering",
        "CYB" to "Cyber Security", "IT" to "Information Technology", "DSC" to "Data Science",
        "MTH" to "Mathematics", "MAT" to "Mathematics", "STA" to "Statistics",
        "ACC" to "Accounting", "ACT" to "Accounting", "BUS" to "Business Administration",
        "BAM" to "Business Admin & Management", "PUB" to "Public Administration",
        "BNK" to "Banking & Finance", "FIN" to "Banking & Finance", "MKT" to "Marketing",
        "EDU" to "Education", "SED" to "Science Education", "BED" to "Business Education",
        "BCH" to "Biochemistry", "MCB" to "Microbiology", "BIO" to "Biology",
        "BOT" to "Botany", "ZOO" to "Zoology", "CHM" to "Chemistry", "ICH" to "Industrial Chemistry",
        "PHY" to "Physics", "GEO" to "Geology", "GEG" to "Geography",
        "MAS" to "Mass Communication", "MAC" to "Mass Communication", "LAW" to "Law",
        "CEG" to "Civil Engineering", "CVE" to "Civil Engineering", "CIV" to "Civil Engineering",
        "EEE" to "Electrical & Electronics Eng.", "ELE" to "Electrical Engineering",
        "MEC" to "Mechanical Engineering", "MEE" to "Mechanical Engineering",
        "CPE" to "Computer Engineering", "CHE" to "Chemical Engineering",
        "PET" to "Petroleum Engineering", "ARC" to "Architecture", "BLD" to "Building",
        "EST" to "Estate Management", "QSV" to "Quantity Surveying", "URP" to "Urban & Regional Planning",
        "SLT" to "Science Lab Tech", "OTM" to "Office Tech & Management",
        "AGR" to "Agriculture", "FST" to "Food Science & Technology",
        "NUR" to "Nursing Science", "NSC" to "Nursing Science", "PHM" to "Pharmacy",
        "MLS" to "Medical Lab Science", "MBBS" to "Medicine & Surgery", "MED" to "Medicine & Surgery",
        "ANA" to "Anatomy", "PHS" to "Physiology", "PUH" to "Public Health",
        "ISL" to "Islamic Studies", "CRS" to "Christian Religious Studies", "ARA" to "Arabic",
        "HAU" to "Hausa", "HIS" to "History", "IRS" to "International Relations",
        "PSY" to "Psychology", "LIS" to "Library & Info Science", "CRM" to "Criminology",
    )

    private val bukFacultyLabels = mapOf(
        "CST" to "Faculty of Computing (BUK)",
        "SCI" to "Faculty of Science (BUK)",
        "SMS" to "Social & Management Sciences (BUK)",
        "ART" to "Faculty of Arts & Islamic Studies (BUK)",
        "EDU" to "Faculty of Education (BUK)",
        "AGR" to "Faculty of Agriculture (BUK)",
        "ENG" to "Faculty of Engineering (BUK)",
        "LAW" to "Faculty of Law (BUK)",
        "BMS" to "Basic Medical Sciences (BUK)",
        "COM" to "Communications (BUK)",
        "EES" to "Earth & Environmental Sciences (BUK)",
        "AHM" to "Allied Health Sciences (BUK)",
    )

    private val knownSchoolCodes = mapOf(
        // Adamawa & North-East
        "ADSU" to Pair("Adamawa State University, Mubi", "Adamawa State"),
        "MAU" to Pair("Modibbo Adama University, Yola", "Adamawa State"),
        "MAUTECH" to Pair("Modibbo Adama University, Yola", "Adamawa State"),
        "FUTY" to Pair("Modibbo Adama University, Yola", "Adamawa State"),
        "AUN" to Pair("American University of Nigeria, Yola", "Adamawa State"),
        "FPM" to Pair("Federal Polytechnic, Mubi", "Adamawa State"),
        "FCEY" to Pair("Federal College of Education, Yola", "Adamawa State"),
        "SPY" to Pair("Adamawa State Polytechnic, Yola", "Adamawa State"),
        "UNIMAID" to Pair("University of Maiduguri", "Borno State"),
        "BOSU" to Pair("Borno State University, Maiduguri", "Borno State"),
        "RAMAT" to Pair("Ramat Polytechnic, Maiduguri", "Borno State"),
        "ATBU" to Pair("Abubakar Tafawa Balewa University, Bauchi", "Bauchi State"),
        "BASUG" to Pair("Bauchi State University, Gadau", "Bauchi State"),
        "FPTB" to Pair("Federal Polytechnic, Bauchi", "Bauchi State"),
        "FUHSA" to Pair("Federal Univ. of Health Sciences, Azare", "Bauchi State"),
        "GSU" to Pair("Gombe State University", "Gombe State"),
        "FUK" to Pair("Federal University of Kashere", "Gombe State"),
        "TSU" to Pair("Taraba State University, Jalingo", "Taraba State"),
        "FUW" to Pair("Federal University, Wukari", "Taraba State"),
        "FUWUKARI" to Pair("Federal University, Wukari", "Taraba State"),
        "YSU" to Pair("Yobe State University, Damaturu", "Yobe State"),
        "FUG" to Pair("Federal University, Gashua", "Yobe State"),
        "FUGASHUA" to Pair("Federal University, Gashua", "Yobe State"),
        // North-West
        "BUK" to Pair("Bayero University, Kano", "Kano State"),
        "KUST" to Pair("Aliko Dangote Univ. of Science & Tech, Wudil", "Kano State"),
        "ADUSTECH" to Pair("Aliko Dangote Univ. of Science & Tech, Wudil", "Kano State"),
        "YMSU" to Pair("Yusuf Maitama Sule University, Kano", "Kano State"),
        "NWU" to Pair("Yusuf Maitama Sule University, Kano", "Kano State"),
        "FCEK" to Pair("Federal College of Education, Kano", "Kano State"),
        "KANOPOLY" to Pair("Kano State Polytechnic", "Kano State"),
        "ABU" to Pair("Ahmadu Bello University, Zaria", "Kaduna State"),
        "KASU" to Pair("Kaduna State University", "Kaduna State"),
        "KADPOLY" to Pair("Kaduna Polytechnic", "Kaduna State"),
        "FCEZ" to Pair("Federal Univ. of Education, Zaria", "Kaduna State"),
        "NDA" to Pair("Nigerian Defence Academy, Kaduna", "Kaduna State"),
        "UMYU" to Pair("Umaru Musa Yar'adua University, Katsina", "Katsina State"),
        "FUDMA" to Pair("Federal University, Dutsin-Ma", "Katsina State"),
        "FCEKT" to Pair("Federal College of Education, Katsina", "Katsina State"),
        "HUKPOLY" to Pair("Hassan Usman Katsina Polytechnic", "Katsina State"),
        "UDUS" to Pair("Usmanu Danfodiyo University, Sokoto", "Sokoto State"),
        "UDUSOK" to Pair("Usmanu Danfodiyo University, Sokoto", "Sokoto State"),
        "SSU" to Pair("Sokoto State University", "Sokoto State"),
        "FUD" to Pair("Federal University, Dutse", "Jigawa State"),
        "SLU" to Pair("Sule Lamido University, Kafin Hausa", "Jigawa State"),
        "FUBK" to Pair("Federal University, Birnin Kebbi", "Kebbi State"),
        "KSUSTA" to Pair("Kebbi State Univ. of Science & Tech, Aliero", "Kebbi State"),
        "FUGUS" to Pair("Federal University, Gusau", "Zamfara State"),
        "ZSU" to Pair("Zamfara State University", "Zamfara State"),
        // North-Central & FCT
        "UNIABUJA" to Pair("University of Abuja", "FCT"),
        "NOUN" to Pair("National Open University of Nigeria", "FCT"),
        "NILE" to Pair("Nile University of Nigeria, Abuja", "FCT"),
        "BAZE" to Pair("Baze University, Abuja", "FCT"),
        "VERITAS" to Pair("Veritas University, Abuja", "FCT"),
        "UJ" to Pair("University of Jos", "Plateau State"),
        "UNIJOS" to Pair("University of Jos", "Plateau State"),
        "PLASU" to Pair("Plateau State University, Bokkos", "Plateau State"),
        "PLAPOLY" to Pair("Plateau State Polytechnic", "Plateau State"),
        "UNILORIN" to Pair("University of Ilorin", "Kwara State"),
        "KWASU" to Pair("Kwara State University, Malete", "Kwara State"),
        "KWARAPOLY" to Pair("Kwara State Polytechnic", "Kwara State"),
        "FPO" to Pair("Federal Polytechnic, Offa", "Kwara State"),
        "FUTMINNA" to Pair("Federal University of Technology, Minna", "Niger State"),
        "FUTMX" to Pair("Federal University of Technology, Minna", "Niger State"),
        "IBBUL" to Pair("Ibrahim Badamasi Babangida Univ., Lapai", "Niger State"),
        "FPB" to Pair("Federal Polytechnic, Bida", "Niger State"),
        "FULAFIA" to Pair("Federal University, Lafia", "Nasarawa State"),
        "NSUK" to Pair("Nasarawa State University, Keffi", "Nasarawa State"),
        "FPN" to Pair("Federal Polytechnic, Nasarawa", "Nasarawa State"),
        "FULOKOJA" to Pair("Federal University, Lokoja", "Kogi State"),
        "KSU" to Pair("Prince Abubakar Audu University, Anyigba", "Kogi State"),
        "PAAU" to Pair("Prince Abubakar Audu University, Anyigba", "Kogi State"),
        "BSU" to Pair("Benue State University, Makurdi", "Benue State"),
        "UAM" to Pair("Joseph Sarwuan Tarka Univ., Makurdi", "Benue State"),
        "FUHSO" to Pair("Federal Univ. of Health Sciences, Otukpo", "Benue State"),
        // South-West
        "UNILAG" to Pair("University of Lagos", "Lagos State"),
        "LASU" to Pair("Lagos State University", "Lagos State"),
        "LASUSTECH" to Pair("Lagos State Univ. of Science & Tech", "Lagos State"),
        "YABATECH" to Pair("Yaba College of Technology", "Lagos State"),
        "PAU" to Pair("Pan-Atlantic University, Lagos", "Lagos State"),
        "CALEB" to Pair("Caleb University, Lagos", "Lagos State"),
        "UI" to Pair("University of Ibadan", "Oyo State"),
        "LAUTECH" to Pair("Ladoke Akintola Univ. of Technology, Ogbomoso", "Oyo State"),
        "TPOLY" to Pair("The Polytechnic, Ibadan", "Oyo State"),
        "OAU" to Pair("Obafemi Awolowo University, Ile-Ife", "Osun State"),
        "UNIOSUN" to Pair("Osun State University", "Osun State"),
        "EDE" to Pair("Federal Polytechnic, Ede", "Osun State"),
        "FUTA" to Pair("Federal University of Technology, Akure", "Ondo State"),
        "AAUA" to Pair("Adekunle Ajasin University, Akungba", "Ondo State"),
        "OAUSTECH" to Pair("Olusegun Agagu Univ. of Science & Tech", "Ondo State"),
        "FUOYE" to Pair("Federal University, Oye-Ekiti", "Ekiti State"),
        "EKSU" to Pair("Ekiti State University, Ado-Ekiti", "Ekiti State"),
        "ABUAD" to Pair("Afe Babalola University, Ado-Ekiti", "Ekiti State"),
        "FUNAAB" to Pair("Federal Univ. of Agriculture, Abeokuta", "Ogun State"),
        "OOU" to Pair("Olabisi Onabanjo University, Ago-Iwoye", "Ogun State"),
        "TASUED" to Pair("Tai Solarin University of Education", "Ogun State"),
        "CU" to Pair("Covenant University, Ota", "Ogun State"),
        "BU" to Pair("Babcock University, Ilishan-Remo", "Ogun State"),
        "MAPOLY" to Pair("Moshood Abiola Polytechnic, Abeokuta", "Ogun State"),
        "FPI" to Pair("Federal Polytechnic, Ilaro", "Ogun State"),
        // South-East & South-South
        "UNN" to Pair("University of Nigeria, Nsukka", "Enugu State"),
        "ESUT" to Pair("Enugu State Univ. of Science & Tech", "Enugu State"),
        "UNIZIK" to Pair("Nnamdi Azikiwe University, Awka", "Anambra State"),
        "COOU" to Pair("Chukwuemeka Odumegwu Ojukwu Univ.", "Anambra State"),
        "FPOKO" to Pair("Federal Polytechnic, Oko", "Anambra State"),
        "FUTO" to Pair("Federal University of Technology, Owerri", "Imo State"),
        "IMSU" to Pair("Imo State University, Owerri", "Imo State"),
        "FPNO" to Pair("Federal Polytechnic, Nekede", "Imo State"),
        "MOUAU" to Pair("Michael Okpara Univ. of Agriculture, Umudike", "Abia State"),
        "ABSU" to Pair("Abia State University, Uturu", "Abia State"),
        "AEFUNAI" to Pair("Alex Ekwueme Federal Univ., Ndufu-Alike", "Ebonyi State"),
        "EBSU" to Pair("Ebonyi State University, Abakaliki", "Ebonyi State"),
        "UNIBEN" to Pair("University of Benin", "Edo State"),
        "AAU" to Pair("Ambrose Alli University, Ekpoma", "Edo State"),
        "AUCHI" to Pair("Auchi Polytechnic", "Edo State"),
        "UNIPORT" to Pair("University of Port Harcourt", "Rivers State"),
        "RSU" to Pair("Rivers State University", "Rivers State"),
        "IAUE" to Pair("Ignatius Ajuru Univ. of Education", "Rivers State"),
        "UNICAL" to Pair("University of Calabar", "Cross River State"),
        "UNICROSS" to Pair("University of Cross River State", "Cross River State"),
        "UNIUYO" to Pair("University of Uyo", "Akwa Ibom State"),
        "AKSU" to Pair("Akwa Ibom State University", "Akwa Ibom State"),
        "FUPRE" to Pair("Federal Univ. of Petroleum Resources, Effurun", "Delta State"),
        "DELSU" to Pair("Delta State University, Abraka", "Delta State"),
        "FUOTUOKE" to Pair("Federal University, Otuoke", "Bayelsa State"),
        "NDU" to Pair("Niger Delta University, Wilberforce Island", "Bayelsa State"),
    )

    private data class BuiltInPattern(
        val id: String,
        val regex: Regex,
        val parser: (MatchResult) -> ParsedRegInfo,
    )

    private val builtInPatterns = listOf(
        // 1. JAMB UTME/DE Registration Number: 202440123456AB
        BuiltInPattern(
            id = "jamb_modern",
            regex = Regex("^(20\\d{2})(\\d{8})([A-Z]{2})$"),
            parser = { m ->
                val yr = m.groupValues[1]
                ParsedRegInfo(
                    schoolName = "JAMB UTME / DE (All Nigerian States)",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "JAMB Reg Number (e.g. 202440123456AB)",
                    admissionYear = yr,
                    entryMode = "UTME / Direct Entry (JAMB)",
                    serialNumber = "${m.groupValues[2]}${m.groupValues[3]}",
                    confidenceNote = "Valid 14-character national JAMB registration format",
                    inferredLevel = calculateLevel(yr, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 2. ADSU Mubi Modern Format: FSS/SOC/23U/0191
        BuiltInPattern(
            id = "adsu_mubi_modern",
            regex = Regex("^([A-Z]{2,4})/([A-Z]{2,4})/(\\d{2})([UD])/(\\d{3,5})$"),
            parser = { m ->
                val fac = m.groupValues[1]
                val dept = m.groupValues[2]
                val yy = m.groupValues[3]
                val modeCode = m.groupValues[4]
                val fullYear = expandYear(yy)
                val mode = if (modeCode == "U") "UTME (100L Entry)" else "Direct Entry (200L Entry)"
                ParsedRegInfo(
                    schoolName = "Adamawa State University, Mubi (Adamawa State)",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "Faculty/Dept/Year/Serial (FSS / FS prefix)",
                    facultyCode = fac,
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = fullYear,
                    entryMode = mode,
                    serialNumber = m.groupValues[5],
                    confidenceNote = facultyLabels[fac] ?: "Faculty code: $fac",
                    inferredLevel = calculateLevel(fullYear, modeCode, InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 3. ADSU Mubi Legacy Format: 23U/0987766
        BuiltInPattern(
            id = "adsu_mubi_legacy",
            regex = Regex("^(\\d{2})([UD])/(\\d{4,8})$"),
            parser = { m ->
                val fullYear = expandYear(m.groupValues[1])
                val modeCode = m.groupValues[2]
                val mode = if (modeCode == "U") "UTME Entry" else "Direct Entry"
                ParsedRegInfo(
                    schoolName = "Adamawa State University, Mubi",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "Year/Serial (24U / 23U prefix)",
                    admissionYear = fullYear,
                    entryMode = mode,
                    serialNumber = m.groupValues[3],
                    confidenceNote = "Standard ADSU Mubi admission format",
                    inferredLevel = calculateLevel(fullYear, modeCode, InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 4. UMYU Katsina: U1/23/CSC/2888
        BuiltInPattern(
            id = "umyu_katsina",
            regex = Regex("^([UD]\\d)/(\\d{2})/([A-Z]{2,5})/(\\d{3,5})$"),
            parser = { m ->
                val modeCode = if (m.groupValues[1].startsWith("D")) "D" else "U"
                val dept = m.groupValues[3]
                val fullYear = expandYear(m.groupValues[2])
                ParsedRegInfo(
                    schoolName = "Umaru Musa Yar'adua University, Katsina",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "UMYU Format (e.g. U1/23/CSC/2888)",
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = fullYear,
                    entryMode = if (modeCode == "D") "Direct Entry" else "UTME Undergraduate",
                    serialNumber = m.groupValues[4],
                    confidenceNote = "Katsina State university matric format",
                    inferredLevel = calculateLevel(fullYear, modeCode, InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 5. GSU Gombe: UG22/ASSG/1215
        BuiltInPattern(
            id = "gsu_gombe",
            regex = Regex("^(UG|DE|PG)(\\d{2})/([A-Z]{2,6})/(\\d{3,5})$"),
            parser = { m ->
                val prefix = m.groupValues[1]
                val modeCode = if (prefix == "DE") "D" else "U"
                val dept = m.groupValues[3]
                val fullYear = expandYear(m.groupValues[2])
                ParsedRegInfo(
                    schoolName = "Gombe State University",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "GSU Format (e.g. UG23/ASSG/1215)",
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = fullYear,
                    entryMode = when (prefix) { "DE" -> "Direct Entry"; "PG" -> "Postgraduate"; else -> "Undergraduate" },
                    serialNumber = m.groupValues[4],
                    confidenceNote = "Gombe State University cohort format",
                    inferredLevel = calculateLevel(fullYear, modeCode, InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 6. YABATECH Lagos: F/ND/24/3710004 or F/HD/24/33450
        BuiltInPattern(
            id = "yabatech_lagos",
            regex = Regex("^([FP])/(ND|HND|HD)/(\\d{2})/(\\d{4,8})$"),
            parser = { m ->
                val studyMode = if (m.groupValues[1] == "F") "Full-Time" else "Part-Time"
                val prog = if (m.groupValues[2] == "ND") "ND" else "HND"
                val fullYear = expandYear(m.groupValues[3])
                ParsedRegInfo(
                    schoolName = "Yaba College of Technology (Lagos State)",
                    institutionType = InstitutionType.POLYTECHNIC.displayName,
                    formatLabel = "YABATECH $studyMode $prog Format",
                    admissionYear = fullYear,
                    entryMode = "$studyMode $prog",
                    serialNumber = m.groupValues[4],
                    confidenceNote = "Official YABATECH matric structure",
                    inferredLevel = calculateLevel(fullYear, if (prog == "HND") "HND" else "ND", InstitutionType.POLYTECHNIC),
                )
            },
        ),
        // 7. FCE Session NCE: NCEK/24-25/21745
        BuiltInPattern(
            id = "fce_session_nce",
            regex = Regex("^(NCE[A-Z]{0,3})/(\\d{2}-\\d{2})/(\\d{3,6})$"),
            parser = { m ->
                val school = when (m.groupValues[1]) {
                    "NCEK" -> "Federal College of Education, Kano"
                    "NCEZ" -> "Federal Univ. of Education, Zaria"
                    "NCEY" -> "Federal College of Education, Yola"
                    "NCEKT" -> "Federal College of Education, Katsina"
                    else -> "College of Education (NCE)"
                }
                val fullYear = expandYear(m.groupValues[2].substringBefore("-"))
                ParsedRegInfo(
                    schoolName = school,
                    institutionType = InstitutionType.COLLEGE_OF_EDUCATION.displayName,
                    formatLabel = "NCE Session Format (e.g. NCEK/24-25/21745)",
                    admissionYear = fullYear,
                    entryMode = "NCE (${m.groupValues[2]})",
                    serialNumber = m.groupValues[3],
                    confidenceNote = "Recognized NCE session format",
                    inferredLevel = calculateLevel(fullYear, "NCE", InstitutionType.COLLEGE_OF_EDUCATION),
                )
            },
        ),
        // 8. NOUN Matric Format: NOU231045678
        BuiltInPattern(
            id = "noun_matric",
            regex = Regex("^NOU(\\d{2})(\\d{6,8})$"),
            parser = { m ->
                val fullYear = expandYear(m.groupValues[1])
                ParsedRegInfo(
                    schoolName = "National Open University of Nigeria (NOUN)",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "NOUN Format (e.g. NOU231045678)",
                    admissionYear = fullYear,
                    entryMode = "Open & Distance Learning",
                    serialNumber = m.groupValues[2],
                    confidenceNote = "Official NOUN matriculation format",
                    inferredLevel = calculateLevel(fullYear, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 9. Covenant University Format: 23CG034567
        BuiltInPattern(
            id = "covenant_matric",
            regex = Regex("^(\\d{2})([A-Z]{2})(\\d{6})$"),
            parser = { m ->
                val fullYear = expandYear(m.groupValues[1])
                ParsedRegInfo(
                    schoolName = "Covenant University, Ota",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "Compact Year/Code/Serial (e.g. 23CG034567)",
                    facultyCode = m.groupValues[2],
                    admissionYear = fullYear,
                    entryMode = "Undergraduate",
                    serialNumber = m.groupValues[3],
                    confidenceNote = "Matches Covenant University matric format",
                    inferredLevel = calculateLevel(fullYear, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 10. AUN Yola Format: A00023456
        BuiltInPattern(
            id = "aun_yola",
            regex = Regex("^A0{1,3}(\\d{5,7})$"),
            parser = { m ->
                ParsedRegInfo(
                    schoolName = "American University of Nigeria, Yola",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "AUN ID Format (e.g. A00023456)",
                    entryMode = "Undergraduate",
                    serialNumber = m.groupValues[1],
                    confidenceNote = "Matches AUN Yola student ID format",
                )
            },
        ),
        // 11. Polytechnic ND/HND Format: FPTB/ND/24/001 or FPM/HND/ACC/24/0012 or KADPOLY/CS/24/001
        BuiltInPattern(
            id = "poly_nd_hnd",
            regex = Regex("^([A-Z]{2,10})/(ND|HND|HD)(?:/([A-Z]{2,5}))?/(20\\d{2}|\\d{2})/(\\d{3,6})$"),
            parser = { m ->
                val school = m.groupValues[1]
                val prog = if (m.groupValues[2] == "ND") "ND" else "HND"
                val dept = m.groupValues[3]
                val year = expandYear(m.groupValues[4])
                ParsedRegInfo(
                    schoolName = expandSchoolCode(school),
                    institutionType = InstitutionType.POLYTECHNIC.displayName,
                    formatLabel = "Polytechnic $prog Format",
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = year,
                    entryMode = "$prog Programme",
                    serialNumber = m.groupValues[5],
                    confidenceNote = "Recognized NBTE ND/HND format",
                    inferredLevel = calculateLevel(year, prog, InstitutionType.POLYTECHNIC),
                )
            },
        ),
        // 12. College of Education NCE Format: FCEY/NCE/24/0045
        BuiltInPattern(
            id = "coe_nce_format",
            regex = Regex("^([A-Z]{2,10})/NCE/(?:([A-Z]{2,5})/)?(20\\d{2}|\\d{2})/(\\d{3,6})$"),
            parser = { m ->
                val school = m.groupValues[1]
                val dept = m.groupValues[2]
                val year = expandYear(m.groupValues[3])
                ParsedRegInfo(
                    schoolName = expandSchoolCode(school),
                    institutionType = InstitutionType.COLLEGE_OF_EDUCATION.displayName,
                    formatLabel = "College of Education (NCE) Format",
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = year,
                    entryMode = "NCE Programme",
                    serialNumber = m.groupValues[4],
                    confidenceNote = "Recognized NCCE NCE format",
                    inferredLevel = calculateLevel(year, "NCE", InstitutionType.COLLEGE_OF_EDUCATION),
                )
            },
        ),
        // 13. UNIBEN / Faculty-Dept-Serial: ENG2304567 or SOC2201234
        BuiltInPattern(
            id = "uniben_compact",
            regex = Regex("^([A-Z]{3})(\\d{2})(\\d{5})$"),
            parser = { m ->
                val dept = m.groupValues[1]
                val year = expandYear(m.groupValues[2])
                ParsedRegInfo(
                    schoolName = "University of Benin / Faculty-Year Format",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "FAC/YY/SERIAL (e.g. ENG2304567)",
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = year,
                    entryMode = "Undergraduate",
                    serialNumber = m.groupValues[3],
                    confidenceNote = "Matches UNIBEN & southern compact matric format",
                    inferredLevel = calculateLevel(year, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 14. School/Year/Dept/Serial (KASU, MAU, UNIJOS, PLASU, FUDMA) + BUK Kano
        BuiltInPattern(
            id = "school_or_buk_year_dept_serial",
            regex = Regex("^([A-Z]{2,10})/(20\\d{2}|\\d{2})/([A-Z]{2,5})/(\\d{3,6})$"),
            parser = { m ->
                val prefix = m.groupValues[1]
                val year = expandYear(m.groupValues[2])
                val dept = m.groupValues[3]
                val serial = m.groupValues[4]
                val knownSchool = knownSchoolCodes[prefix]
                val bukFac = bukFacultyLabels[prefix]
                val instTypeStr = inferInstitutionFromSchoolCode(prefix)
                val instType = InstitutionType.fromLabel(instTypeStr)
                when {
                    knownSchool != null -> ParsedRegInfo(
                        schoolName = "${knownSchool.first} (${knownSchool.second})",
                        institutionType = instTypeStr,
                        formatLabel = "SCHOOL/YEAR/DEPT/SERIAL",
                        departmentCode = dept,
                        departmentHint = deptHints[dept] ?: dept,
                        admissionYear = year,
                        entryMode = "Regular Admission",
                        serialNumber = serial,
                        confidenceNote = "Recognized school code: $prefix",
                        inferredLevel = calculateLevel(year, "U", instType),
                    )
                    bukFac != null && serial.length >= 4 -> ParsedRegInfo(
                        schoolName = "Bayero University, Kano (Kano State)",
                        institutionType = InstitutionType.UNIVERSITY.displayName,
                        formatLabel = "BUK Format (e.g. CST/23/COM/00730)",
                        facultyCode = prefix,
                        departmentCode = dept,
                        departmentHint = deptHints[dept] ?: dept,
                        admissionYear = year,
                        entryMode = "Undergraduate",
                        serialNumber = serial,
                        confidenceNote = bukFac,
                        inferredLevel = calculateLevel(year, "U", InstitutionType.UNIVERSITY),
                    )
                    else -> ParsedRegInfo(
                        schoolName = expandSchoolCode(prefix),
                        institutionType = instTypeStr,
                        formatLabel = "SCHOOL/YEAR/DEPT/SERIAL",
                        departmentCode = dept,
                        departmentHint = deptHints[dept] ?: dept,
                        admissionYear = year,
                        entryMode = "Regular Admission",
                        serialNumber = serial,
                        confidenceNote = "Recognized Nigerian institution prefix: $prefix",
                        inferredLevel = calculateLevel(year, "U", instType),
                    )
                }
            },
        ),
        // 15. School/Dept/Year/Serial: UNIMAID/SOC/23/0451, TSU/CSC/24/0012
        BuiltInPattern(
            id = "school_dept_year_serial",
            regex = Regex("^([A-Z]{2,10})/([A-Z]{2,6})/(20\\d{2}|\\d{2})/(\\d{3,6})$"),
            parser = { m ->
                val school = m.groupValues[1]
                val dept = m.groupValues[2]
                val year = expandYear(m.groupValues[3])
                val instTypeStr = inferInstitutionFromSchoolCode(school)
                ParsedRegInfo(
                    schoolName = expandSchoolCode(school),
                    institutionType = instTypeStr,
                    formatLabel = "SCHOOL/DEPT/YEAR/SERIAL",
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = year,
                    entryMode = "Regular Admission",
                    serialNumber = m.groupValues[4],
                    confidenceNote = "Recognized institution prefix: $school",
                    inferredLevel = calculateLevel(year, "U", InstitutionType.fromLabel(instTypeStr)),
                )
            },
        ),
        // 16. UNILORIN / OAU / Classic Dash Format: CSC/2023/001 or CSC-2023-001
        BuiltInPattern(
            id = "dept_year_serial",
            regex = Regex("^([A-Z]{2,6})[/-](20\\d{2}|\\d{2})[/-](\\d{3,6})$"),
            parser = { m ->
                val dept = m.groupValues[1]
                val year = expandYear(m.groupValues[2])
                val instTypeStr = inferInstitutionFromDept(dept)
                ParsedRegInfo(
                    schoolName = "Standard Nigerian Higher-Ed Format",
                    institutionType = instTypeStr,
                    formatLabel = "DEPT/YEAR/SERIAL (e.g. CSC/2023/001)",
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = year,
                    entryMode = "Standard Admission",
                    serialNumber = m.groupValues[3],
                    confidenceNote = "Used across Nigerian Universities, Polytechnics & COEs",
                    inferredLevel = calculateLevel(year, "U", InstitutionType.fromLabel(instTypeStr)),
                )
            },
        ),
        // 17. Compact Northern Format (ABU, ATBU, FUD, FUBK, FUGUS, FUW): U23CS1001, P22EN1045
        BuiltInPattern(
            id = "compact_uni_code",
            regex = Regex("^([UDP])(\\d{2})([A-Z]{2,4})(\\d{4})$"),
            parser = { m ->
                val modePrefix = m.groupValues[1]
                val fullYear = expandYear(m.groupValues[2])
                val dept = m.groupValues[3]
                val modeCode = if (modePrefix == "D") "D" else "U"
                ParsedRegInfo(
                    schoolName = "ABU Zaria / Northern Compact Matric Format",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "Compact Matric (e.g. U23CS1001)",
                    departmentCode = dept,
                    departmentHint = deptHints[dept] ?: dept,
                    admissionYear = fullYear,
                    entryMode = when (modePrefix) { "U" -> "UTME Undergraduate"; "D" -> "Direct Entry"; else -> "Postgraduate" },
                    serialNumber = m.groupValues[4],
                    confidenceNote = "Matches ABU, ATBU, FUD, FUGUS & northern formats",
                    inferredLevel = calculateLevel(fullYear, modeCode, InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 18. UNILAG 9-digit Matric Format: 230401001 or 2352HJ063
        BuiltInPattern(
            id = "unilag_9_char",
            regex = Regex("^(1[5-9]|2[0-9])(\\d{2}[A-Z0-9]{2})(\\d{3})$"),
            parser = { m ->
                val fullYear = expandYear(m.groupValues[1])
                ParsedRegInfo(
                    schoolName = "University of Lagos (Lagos State)",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "UNILAG Format (e.g. 230401001)",
                    admissionYear = fullYear,
                    entryMode = "Undergraduate",
                    serialNumber = m.groupValues[3],
                    confidenceNote = "Matches UNILAG 9-character matric number",
                    inferredLevel = calculateLevel(fullYear, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 19. LASU 12-Digit Matric Format: 232301210017
        BuiltInPattern(
            id = "lasu_12_digit",
            regex = Regex("^(1[5-9]|2[0-9])(\\d{10})$"),
            parser = { m ->
                val fullYear = expandYear(m.groupValues[1])
                ParsedRegInfo(
                    schoolName = "Lagos State University (LASU)",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "LASU 12-Digit Matric (e.g. 232301210017)",
                    admissionYear = fullYear,
                    entryMode = "Undergraduate",
                    serialNumber = m.groupValues[2].takeLast(4),
                    confidenceNote = "Matches LASU year-prefixed matric format",
                    inferredLevel = calculateLevel(fullYear, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 20. LAUTECH / FUOYE / Year-prefixed 10-Digit: 2023011133
        BuiltInPattern(
            id = "lautech_10_digit",
            regex = Regex("^(20[12]\\d)(\\d{6})$"),
            parser = { m ->
                val fullYear = m.groupValues[1]
                ParsedRegInfo(
                    schoolName = "LAUTECH / Year-Prefixed 10-Digit University Format",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "10-Digit Format (e.g. 2023011133)",
                    admissionYear = fullYear,
                    entryMode = "Undergraduate",
                    serialNumber = m.groupValues[2],
                    confidenceNote = "Matches 4-digit year + 6-digit student ID",
                    inferredLevel = calculateLevel(fullYear, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 21. UI Ibadan 6-Digit Matric: 235432
        BuiltInPattern(
            id = "ui_6_digit",
            regex = Regex("^([12]\\d{5})$"),
            parser = { m ->
                ParsedRegInfo(
                    schoolName = "University of Ibadan (Oyo State)",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "UI 6-Digit Matric (e.g. 235432)",
                    entryMode = "Sequential Matriculation",
                    serialNumber = m.groupValues[1],
                    confidenceNote = "Matches UI lifelong 6-digit matric number",
                )
            },
        ),
        // 22. UNN / UNIZIK / Year-slash-Serial: 2023/123456
        BuiltInPattern(
            id = "year_slash_serial",
            regex = Regex("^(20\\d{2})/(\\d{5,8})$"),
            parser = { m ->
                val fullYear = m.groupValues[1]
                ParsedRegInfo(
                    schoolName = "UNN / UNIZIK / Year-Serial Format",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "YEAR/SERIAL (e.g. 2023/123456)",
                    admissionYear = fullYear,
                    entryMode = "Standard Matriculation",
                    serialNumber = m.groupValues[2],
                    confidenceNote = "Common across UNN, UNIZIK & federal universities",
                    inferredLevel = calculateLevel(fullYear, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 23. UNILORIN / FUTA / FUTO Dash-or-Slash Matric: 23/52HA001 or CSC/23/0012
        BuiltInPattern(
            id = "year_faculty_alphanum",
            regex = Regex("^(1[5-9]|2[0-9])/([A-Z0-9]{4,8})$"),
            parser = { m ->
                val fullYear = expandYear(m.groupValues[1])
                ParsedRegInfo(
                    schoolName = "UNILORIN / Standard Year-Code Format",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "YY/CODE (e.g. 23/52HA001)",
                    admissionYear = fullYear,
                    entryMode = "Undergraduate",
                    serialNumber = m.groupValues[2],
                    confidenceNote = "Matches UNILORIN & Nigerian year-prefixed formats",
                    inferredLevel = calculateLevel(fullYear, "U", InstitutionType.UNIVERSITY),
                )
            },
        ),
        // 24. Legacy JAMB 10-Char: 98765432AB
        BuiltInPattern(
            id = "jamb_legacy",
            regex = Regex("^(\\d{8})([A-Z]{2})$"),
            parser = { m ->
                ParsedRegInfo(
                    schoolName = "JAMB UTME / DE (Legacy Format)",
                    institutionType = InstitutionType.UNIVERSITY.displayName,
                    formatLabel = "Legacy JAMB Reg (e.g. 98765432AB)",
                    entryMode = "UTME / Direct Entry",
                    serialNumber = m.groupValues[1] + m.groupValues[2],
                    confidenceNote = "Valid 10-character legacy JAMB registration number",
                )
            },
        ),
        // 25. General Slash/Dash Accredited School Format: e.g. ATBU/23/00123 or KASU/23/SOC/1022
        BuiltInPattern(
            id = "general_delimited",
            regex = Regex("^([A-Z0-9]{2,12})([/-][A-Z0-9]{2,10}){2,4}$"),
            parser = { m ->
                val raw = m.value
                val parts = raw.split('/', '-')
                val prefix = parts.firstOrNull().orEmpty()
                val yearMatch = Regex("(20[12]\\d)|\\b([12]\\d)([UD]?)\\b").find(raw)
                val fullYear = when {
                    yearMatch?.groupValues?.get(1)?.isNotEmpty() == true -> yearMatch.groupValues[1]
                    yearMatch?.groupValues?.get(2)?.isNotEmpty() == true -> expandYear(yearMatch.groupValues[2])
                    else -> ""
                }
                val modeCode = if (raw.contains(Regex("\\d{2}D"))) "D" else "U"
                val instTypeStr = inferInstitutionFromSchoolCode(prefix)
                val instType = InstitutionType.fromLabel(instTypeStr)
                val foundDept = parts.firstOrNull { deptHints.containsKey(it) }.orEmpty()
                ParsedRegInfo(
                    schoolName = expandSchoolCode(prefix),
                    institutionType = instTypeStr,
                    formatLabel = "Accredited Tertiary Format",
                    departmentCode = foundDept,
                    departmentHint = deptHints[foundDept] ?: foundDept,
                    admissionYear = fullYear,
                    entryMode = if (modeCode == "D") "Direct Entry" else "Regular Admission",
                    serialNumber = parts.lastOrNull().orEmpty(),
                    confidenceNote = "Matches structured Nigerian student number pattern",
                    inferredLevel = if (fullYear.isNotBlank()) calculateLevel(fullYear, modeCode, instType) else "",
                )
            },
        ),
    )

    fun matchPattern(
        rawInput: String,
        customRules: List<RegPatternRule>,
        selectedSchoolName: String = "",
        selectedInstitutionType: InstitutionType = InstitutionType.UNIVERSITY,
    ): ParsedRegInfo? {
        val formatted = RegNumberUtils.formatRegNumber(rawInput)
        if (formatted.length < 5 || formatted.length > 32) return null

        // Check Admin-managed Firestore custom school rules FIRST
        for (rule in customRules.filter { it.active }) {
            val matched = try {
                Regex(rule.regexPattern, RegexOption.IGNORE_CASE).matches(formatted)
            } catch (_: Exception) {
                false
            }
            if (matched) {
                val yr = extractYearFallback(formatted)
                return ParsedRegInfo(
                    schoolName = selectedSchoolName.ifBlank { rule.schoolName },
                    institutionType = rule.institutionType,
                    formatLabel = "School Rule • ${rule.sampleFormat}",
                    admissionYear = yr,
                    confidenceNote = rule.notes.ifBlank { "Verified against official school rule." },
                    inferredLevel = if (yr.isNotBlank()) calculateLevel(yr, detectModeCode(formatted), InstitutionType.fromLabel(rule.institutionType)) else "",
                )
            }
        }

        // Check built-in Nigerian higher-ed formats
        for (pattern in builtInPatterns) {
            val m = pattern.regex.matchEntire(formatted)
            if (m != null) {
                val base = pattern.parser(m)
                val finalLevel = base.inferredLevel.ifBlank {
                    val yr = base.admissionYear.ifBlank { extractYearFallback(formatted) }
                    if (yr.isNotBlank()) calculateLevel(yr, detectModeCode(formatted), selectedInstitutionType) else ""
                }
                return if (selectedSchoolName.isNotBlank() &&
                    (base.schoolName.startsWith("Standard") || base.schoolName.startsWith("General") ||
                        base.schoolName.contains("Institution") || base.schoolName.contains("Compact"))
                ) {
                    base.copy(
                        schoolName = selectedSchoolName,
                        institutionType = selectedInstitutionType.displayName,
                        inferredLevel = finalLevel,
                    )
                } else {
                    base.copy(inferredLevel = finalLevel)
                }
            }
        }
        // Flexible fallback: accept any valid school Reg Number starting with letters (e.g. FSS, FS, UNI)
        // or an entry-year/mode prefix (e.g. 24U, 23U, 25D, 2024...) containing at least one digit.
        val startsWithValidPrefix =
            Regex("^[A-Z]{2,}").containsMatchIn(formatted) ||
                Regex("^\\d{2}[UD]").containsMatchIn(formatted) ||
                Regex("^20\\d{2}").containsMatchIn(formatted)
        if (RegNumberUtils.isValidRegNumberInput(formatted) && startsWithValidPrefix) {
            val prefixToken = formatted.substringBefore('/').substringBefore('-').take(6)
            val yr = extractYearFallback(formatted)
            val modeCode = detectModeCode(formatted)
            val level = if (yr.isNotBlank()) calculateLevel(yr, modeCode, selectedInstitutionType) else ""
            return ParsedRegInfo(
                schoolName = selectedSchoolName.ifBlank { "Accredited Nigerian Institution" },
                institutionType = selectedInstitutionType.displayName,
                formatLabel = "Verified Prefix ($prefixToken)",
                admissionYear = yr,
                entryMode = when (modeCode) {
                    "U" -> "UTME Entry"
                    "D" -> "Direct Entry"
                    "HND" -> "HND Entry"
                    "ND" -> "ND Entry"
                    "NCE" -> "NCE Entry"
                    else -> ""
                },
                confidenceNote = "Valid school prefix recognized. Ready to register.",
                inferredLevel = level,
            )
        }
        return null
    }

    /**
     * Automatically calculates student's current academic Level from admission year & mode.
     * Example (session year 2026):
     * - 23U/0000 -> 2026 - 2023 + 1 = 4 -> 400 Level
     * - 24U/0000 -> 300 Level
     * - 25U/0000 -> 200 Level
     * - 26U/0000 -> 100 Level
     * - 24D/0000 -> Direct Entry (+100L) -> 400 Level
     */
    fun calculateLevel(
        admissionYearRaw: String,
        modeCode: String,
        institutionType: InstitutionType,
    ): String {
        val cleanYear = expandYear(admissionYearRaw).toIntOrNull() ?: return ""
        if (cleanYear < 2015 || cleanYear > CURRENT_ACADEMIC_YEAR) return ""
        val yearsElapsed = (CURRENT_ACADEMIC_YEAR - cleanYear).coerceAtLeast(0)
        return when (institutionType) {
            InstitutionType.POLYTECHNIC, InstitutionType.MONOTECHNIC -> {
                if (modeCode.equals("HND", ignoreCase = true) || modeCode.equals("HD", ignoreCase = true)) {
                    if (yearsElapsed >= 1) "HND 2" else "HND 1"
                } else {
                    when (yearsElapsed) {
                        0 -> "ND 1"
                        1 -> "ND 2"
                        2 -> "HND 1"
                        else -> "HND 2"
                    }
                }
            }
            InstitutionType.COLLEGE_OF_EDUCATION -> {
                when (yearsElapsed) {
                    0 -> "NCE 1"
                    1 -> "NCE 2"
                    else -> "NCE 3"
                }
            }
            InstitutionType.UNIVERSITY -> {
                val baseStep = yearsElapsed + 1 + if (modeCode.equals("D", ignoreCase = true)) 1 else 0
                val clamped = baseStep.coerceIn(1, 5)
                "${clamped * 100} Level"
            }
        }
    }

    fun inferLevelFromRaw(rawInput: String, institutionType: InstitutionType): String {
        val formatted = RegNumberUtils.formatRegNumber(rawInput)
        val yr = extractYearFallback(formatted)
        if (yr.isBlank()) return ""
        val mode = detectModeCode(formatted)
        return calculateLevel(yr, mode, institutionType)
    }

    fun sampleHintForSchool(shortName: String, type: InstitutionType): String =
        when (shortName.uppercase(Locale.ROOT)) {
            "ADSU" -> "Starts with FSS, FS, or 24U/23U"
            "BUK" -> "Starts with CST, SMS, or faculty prefix"
            "ABU" -> "Starts with U or your ABU prefix"
            "UNILAG", "LASU", "UI", "LAUTECH" -> "Enter your matric number"
            "YABATECH" -> "Starts with F/ND, P/ND, or HND"
            "UMYU" -> "Starts with U1 or school prefix"
            "GSU" -> "Starts with UG or school prefix"
            "NOUN" -> "Starts with NOU"
            "UNIMAID" -> "Starts with UNIMAID or dept prefix"
            "UNILORIN" -> "Enter your year & faculty prefix"
            "UNIBEN" -> "Starts with faculty prefix (e.g. ENG)"
            "FPM", "FPTB", "KADPOLY" -> "Starts with ${shortName.uppercase(Locale.ROOT)} or ND/HND"
            "FCEK", "FCEY", "FCEZ" -> "Starts with NCE or ${shortName.uppercase(Locale.ROOT)}"
            else -> when (type) {
                InstitutionType.POLYTECHNIC -> "Enter Reg Number (e.g. ND/... or HND/...)"
                InstitutionType.COLLEGE_OF_EDUCATION -> "Enter Reg Number (e.g. NCE/... or FCE/...)"
                InstitutionType.MONOTECHNIC -> "Enter Reg Number (e.g. ND/... or ${shortName.ifBlank { "TECH" }}/...)"
                InstitutionType.UNIVERSITY -> "Enter Reg Number (e.g. FSS/..., FS/..., or 24U/...)"
            }
        }

    private fun extractYearFallback(formatted: String): String {
        Regex("(20[12]\\d)").find(formatted)?.let { return it.groupValues[1] }
        Regex("(?:^|[/\\-A-Z])(1[5-9]|2[0-6])([UD]|[/\\-])").find(formatted)?.let {
            return expandYear(it.groupValues[1])
        }
        return ""
    }

    private fun detectModeCode(formatted: String): String = when {
        formatted.contains("/HND") || formatted.contains("/HD") -> "HND"
        formatted.contains("/ND") -> "ND"
        formatted.contains("NCE") -> "NCE"
        formatted.contains(Regex("\\d{2}D(?:/|$)")) || formatted.startsWith("DE") || formatted.startsWith("D") -> "D"
        else -> "U"
    }

    private fun expandYear(raw: String): String {
        val clean = raw.trim()
        return if (clean.length == 2) "20$clean" else clean
    }

    private fun expandSchoolCode(code: String): String {
        val info = knownSchoolCodes[code.uppercase(Locale.ROOT)]
        return if (info != null) "${info.first} (${info.second})" else "$code Institution"
    }

    private fun inferInstitutionFromSchoolCode(code: String): String {
        val upper = code.uppercase(Locale.ROOT)
        return when {
            upper.contains("POLY") || upper.startsWith("FPT") || upper in setOf("FPM", "YABATECH", "MAPOLY", "FPO", "FPB", "FPN", "FPI", "FPOKO", "FPNO", "AUCHI", "TPOLY", "SPY", "RAMAT") ->
                InstitutionType.POLYTECHNIC.displayName
            upper.contains("FCE") || upper.contains("COE") || upper.startsWith("NCE") ->
                InstitutionType.COLLEGE_OF_EDUCATION.displayName
            else -> InstitutionType.UNIVERSITY.displayName
        }
    }

    private fun inferInstitutionFromDept(dept: String): String = when (dept.uppercase(Locale.ROOT)) {
        "EDU", "SED", "BED", "PED" -> InstitutionType.COLLEGE_OF_EDUCATION.displayName
        "SLT", "OTM", "BAM" -> InstitutionType.POLYTECHNIC.displayName
        else -> InstitutionType.UNIVERSITY.displayName
    }
}
