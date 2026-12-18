package com.example.qabiltoo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

data class CountryLocation(
    val name: String,
    val isoCode: String,
    val dialCode: String,
    val flag: String,
    val statesAndCities: Map<String, List<String>>,
) {
    val callingLabel: String get() = "$flag $dialCode ($name)"
    val shortCallingLabel: String get() = "$flag $dialCode"
}

object WorldLocationData {
    const val GUIDANCE_PHONE_NUMBER = "6398199363"
    const val GUIDANCE_PHONE_E164 = "+916398199363"
    const val GUIDANCE_PHONE_DISPLAY = "+91 63981 99363"

    val FATHER_OCCUPATION_OPTIONS: List<String> = listOf(
        "Employed / Job",
        "Business",
        "Retired",
        "Expired / Deceased",
        "Other",
    )

    val PHOTO_PRIVACY_OPTIONS: List<Pair<String, String>> = listOf(
        "mutual_or_approved" to "Blurred until Mutual Match or Photo Request Accepted",
        "all_verified" to "Visible to All Verified Members",
        "private" to "Private (Unlock only when I accept Photo Request)",
    )

    fun photoPrivacyLabel(code: String): String =
        PHOTO_PRIVACY_OPTIONS.firstOrNull { it.first == code }?.second
            ?: PHOTO_PRIVACY_OPTIONS.first().second

    fun openDialer(context: Context, rawPhone: String) {
        val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
        if (cleaned.isBlank()) {
            Toast.makeText(context, "No phone number available.", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Unable to open phone dialer.", Toast.LENGTH_SHORT).show()
        }
    }

    val ALL_COUNTRIES: List<CountryLocation> = listOf(
        CountryLocation(
            name = "India",
            isoCode = "IN",
            dialCode = "+91",
            flag = "🇮🇳",
            statesAndCities = linkedMapOf(
                "Maharashtra" to listOf("Mumbai", "Pune", "Nagpur", "Thane", "Nashik", "Aurangabad (Chhatrapati Sambhajinagar)", "Navi Mumbai", "Solapur", "Kolhapur", "Malegaon", "Bhiwandi", "Akola", "Amravati"),
                "Delhi (NCT)" to listOf("New Delhi", "South Delhi", "Central Delhi", "East Delhi", "West Delhi", "North Delhi", "Okhla / Jamia Nagar", "Dwarka", "Rohini"),
                "Uttar Pradesh" to listOf("Lucknow", "Noida", "Ghaziabad", "Kanpur", "Aligarh", "Agra", "Varanasi", "Prayagraj", "Meerut", "Bareilly", "Moradabad", "Saharanpur", "Rampur", "Gorakhpur", "Muzaffarnagar", "Deoband", "Azamgarh", "Firozabad", "Jhansi", "Mathura"),
                "Telangana" to listOf("Hyderabad", "Secunderabad", "Warangal", "Nizamabad", "Karimnagar", "Khammam", "Mahbubnagar"),
                "Karnataka" to listOf("Bengaluru", "Mysuru", "Mangaluru", "Hubballi-Dharwad", "Belagavi", "Kalaburagi (Gulbarga)", "Bidar", "Vijayapura", "Shivamogga"),
                "Tamil Nadu" to listOf("Chennai", "Coimbatore", "Madurai", "Tiruchirappalli", "Salem", "Vellore", "Tirunelveli", "Erode", "Ambur", "Vaniyambadi"),
                "Kerala" to listOf("Kochi", "Kozhikode", "Thiruvananthapuram", "Malappuram", "Thrissur", "Kannur", "Kollam", "Kasaragod", "Palakkad", "Alappuzha"),
                "Gujarat" to listOf("Ahmedabad", "Surat", "Vadodara", "Rajkot", "Bhavnagar", "Jamnagar", "Bharuch", "Anand", "Godhra", "Gandhinagar", "Navsari"),
                "West Bengal" to listOf("Kolkata", "Howrah", "Asansol", "Siliguri", "Durgapur", "Murshidabad", "Malda", "Bardhaman", "Kharagpur"),
                "Rajasthan" to listOf("Jaipur", "Jodhpur", "Ajmer", "Udaipur", "Kota", "Bikaner", "Alwar", "Sikar", "Tonk", "Bhilwara"),
                "Madhya Pradesh" to listOf("Bhopal", "Indore", "Jabalpur", "Gwalior", "Ujjain", "Burhanpur", "Dewas", "Ratlam", "Sagar"),
                "Bihar" to listOf("Patna", "Gaya", "Bhagalpur", "Muzaffarpur", "Darbhanga", "Purnia", "Kishanganj", "Siwan", "Araria", "Katihar", "Sasaram"),
                "Jharkhand" to listOf("Ranchi", "Jamshedpur", "Dhanbad", "Bokaro", "Hazaribagh", "Giridih", "Deoghar"),
                "Haryana" to listOf("Gurugram", "Faridabad", "Panipat", "Ambala", "Karnal", "Sonipat", "Rohtak", "Hisar", "Nuh (Mewat)"),
                "Punjab" to listOf("Chandigarh", "Ludhiana", "Amritsar", "Jalandhar", "Patiala", "Malerkotla", "Mohali", "Bathinda"),
                "Jammu & Kashmir" to listOf("Srinagar", "Jammu", "Anantnag", "Baramulla", "Sopore", "Pulwama", "Udhampur", "Kupwara"),
                "Andhra Pradesh" to listOf("Visakhapatnam", "Vijayawada", "Guntur", "Kurnool", "Nellore", "Kadapa", "Tirupati", "Anantapur", "Kakinada"),
                "Assam" to listOf("Guwahati", "Silchar", "Dibrugarh", "Nagaon", "Dhubri", "Karimganj", "Jorhat", "Barpeta"),
                "Uttarakhand" to listOf("Dehradun", "Haridwar", "Roorkee", "Haldwani", "Kashipur", "Rudrapur", "Nainital"),
                "Chhattisgarh" to listOf("Raipur", "Bhilai", "Bilaspur", "Durg", "Korba", "Raigarh"),
                "Odisha" to listOf("Bhubaneswar", "Cuttack", "Rourkela", "Sambalpur", "Berhampur", "Balasore"),
                "Goa" to listOf("Panaji", "Margao", "Vasco da Gama", "Mapusa", "Ponda"),
                "Himachal Pradesh" to listOf("Shimla", "Dharamshala", "Solan", "Mandi", "Kullu"),
                "Chandigarh" to listOf("Chandigarh"),
                "Puducherry" to listOf("Puducherry", "Karaikal"),
                "Ladakh" to listOf("Leh", "Kargil"),
                "Tripura" to listOf("Agartala", "Udaipur"),
                "Meghalaya" to listOf("Shillong", "Tura"),
                "Manipur" to listOf("Imphal", "Thoubal"),
                "Nagaland" to listOf("Kohima", "Dimapur"),
                "Sikkim" to listOf("Gangtok", "Namchi"),
                "Arunachal Pradesh" to listOf("Itanagar", "Naharlagun"),
                "Mizoram" to listOf("Aizawl", "Lunglei"),
            ),
        ),
        CountryLocation(
            name = "United Arab Emirates",
            isoCode = "AE",
            dialCode = "+971",
            flag = "🇦🇪",
            statesAndCities = linkedMapOf(
                "Dubai" to listOf("Dubai", "Deira", "Bur Dubai", "Dubai Marina", "Jumeirah", "Al Nahda"),
                "Abu Dhabi" to listOf("Abu Dhabi", "Al Ain", "Al Dhafra", "Khalifa City"),
                "Sharjah" to listOf("Sharjah", "Al Majaz", "Khor Fakkan", "Kalba"),
                "Ajman" to listOf("Ajman"),
                "Ras Al Khaimah" to listOf("Ras Al Khaimah"),
                "Fujairah" to listOf("Fujairah"),
                "Umm Al Quwain" to listOf("Umm Al Quwain"),
            ),
        ),
        CountryLocation(
            name = "Saudi Arabia",
            isoCode = "SA",
            dialCode = "+966",
            flag = "🇸🇦",
            statesAndCities = linkedMapOf(
                "Riyadh Province" to listOf("Riyadh", "Al Kharj", "Diriyah"),
                "Makkah Province" to listOf("Jeddah", "Makkah", "Taif", "Rabigh"),
                "Madinah Province" to listOf("Madinah", "Yanbu", "Al-Ula"),
                "Eastern Province" to listOf("Dammam", "Al Khobar", "Dhahran", "Jubail", "Al-Ahsa (Hofuf)"),
                "Asir Province" to listOf("Abha", "Khamis Mushait"),
                "Tabuk Province" to listOf("Tabuk", "NEOM"),
                "Qassim Province" to listOf("Buraidah", "Unaizah"),
            ),
        ),
        CountryLocation(
            name = "United Kingdom",
            isoCode = "GB",
            dialCode = "+44",
            flag = "🇬🇧",
            statesAndCities = linkedMapOf(
                "England" to listOf("London", "Birmingham", "Manchester", "Bradford", "Leeds", "Leicester", "Liverpool", "Bristol", "Sheffield", "Luton", "Slough", "Oxford", "Cambridge", "Coventry", "Blackburn", "Nottingham", "Newcastle"),
                "Scotland" to listOf("Glasgow", "Edinburgh", "Aberdeen", "Dundee"),
                "Wales" to listOf("Cardiff", "Swansea", "Newport"),
                "Northern Ireland" to listOf("Belfast", "Derry"),
            ),
        ),
        CountryLocation(
            name = "United States",
            isoCode = "US",
            dialCode = "+1",
            flag = "🇺🇸",
            statesAndCities = linkedMapOf(
                "California" to listOf("San Francisco", "San Jose", "Los Angeles", "San Diego", "Fremont", "Irvine", "Sacramento", "Anaheim"),
                "Texas" to listOf("Houston", "Dallas", "Austin", "Plano", "Irving", "San Antonio", "Sugar Land", "Richardson"),
                "New York" to listOf("New York City", "Brooklyn", "Queens", "Buffalo", "Albany", "Long Island", "Rochester"),
                "New Jersey" to listOf("Jersey City", "Edison", "Newark", "Paterson", "Princeton", "Iselin"),
                "Illinois" to listOf("Chicago", "Naperville", "Schaumburg", "Oak Brook", "Skokie"),
                "Michigan" to listOf("Detroit", "Dearborn", "Ann Arbor", "Troy", "Canton"),
                "Virginia" to listOf("Ashburn", "Herndon", "Fairfax", "Arlington", "Reston", "Richmond"),
                "Washington" to listOf("Seattle", "Bellevue", "Redmond", "Tacoma"),
                "Georgia" to listOf("Atlanta", "Alpharetta", "Marietta", "Duluth"),
                "Florida" to listOf("Miami", "Orlando", "Tampa", "Jacksonville", "Fort Lauderdale"),
                "Massachusetts" to listOf("Boston", "Cambridge", "Worcester"),
                "Maryland" to listOf("Baltimore", "Bethesda", "Silver Spring", "Rockville"),
                "Pennsylvania" to listOf("Philadelphia", "Pittsburgh", "Allentown"),
                "Ohio" to listOf("Columbus", "Cleveland", "Cincinnati"),
                "North Carolina" to listOf("Charlotte", "Raleigh", "Durham"),
            ),
        ),
        CountryLocation(
            name = "Canada",
            isoCode = "CA",
            dialCode = "+1",
            flag = "🇨🇦",
            statesAndCities = linkedMapOf(
                "Ontario" to listOf("Toronto", "Mississauga", "Brampton", "Ottawa", "Markham", "Oakville", "Waterloo", "Hamilton", "London"),
                "British Columbia" to listOf("Vancouver", "Surrey", "Burnaby", "Richmond", "Victoria"),
                "Alberta" to listOf("Calgary", "Edmonton", "Red Deer"),
                "Quebec" to listOf("Montreal", "Laval", "Quebec City"),
                "Manitoba" to listOf("Winnipeg"),
                "Nova Scotia" to listOf("Halifax"),
            ),
        ),
        CountryLocation(
            name = "Qatar",
            isoCode = "QA",
            dialCode = "+974",
            flag = "🇶🇦",
            statesAndCities = linkedMapOf(
                "Doha" to listOf("Doha", "West Bay", "Al Sadd", "Lusail"),
                "Al Rayyan" to listOf("Al Rayyan", "Education City"),
                "Al Wakrah" to listOf("Al Wakrah", "Mesaieed"),
                "Al Khor" to listOf("Al Khor"),
            ),
        ),
        CountryLocation(
            name = "Kuwait",
            isoCode = "KW",
            dialCode = "+965",
            flag = "🇰🇼",
            statesAndCities = linkedMapOf(
                "Al Asimah" to listOf("Kuwait City", "Sharq"),
                "Hawalli" to listOf("Salmiya", "Hawalli", "Jabriya"),
                "Farwaniya" to listOf("Farwaniya", "Khaitan"),
                "Ahmadi" to listOf("Fahaheel", "Mangaf", "Mahboula"),
            ),
        ),
        CountryLocation(
            name = "Oman",
            isoCode = "OM",
            dialCode = "+968",
            flag = "🇴🇲",
            statesAndCities = linkedMapOf(
                "Muscat" to listOf("Muscat", "Ruwi", "Seeb", "Muttrah", "Bawshar"),
                "Dhofar" to listOf("Salalah"),
                "Al Batinah" to listOf("Sohar", "Barka"),
                "Ad Dakhiliyah" to listOf("Nizwa"),
            ),
        ),
        CountryLocation(
            name = "Bahrain",
            isoCode = "BH",
            dialCode = "+973",
            flag = "🇧🇭",
            statesAndCities = linkedMapOf(
                "Capital Governorate" to listOf("Manama", "Juffair", "Seef"),
                "Muharraq" to listOf("Muharraq", "Amwaj Islands"),
                "Southern Governorate" to listOf("Riffa", "Isa Town"),
                "Northern Governorate" to listOf("Hamad Town", "Saar"),
            ),
        ),
        CountryLocation(
            name = "Pakistan",
            isoCode = "PK",
            dialCode = "+92",
            flag = "🇵🇰",
            statesAndCities = linkedMapOf(
                "Punjab" to listOf("Lahore", "Rawalpindi", "Faisalabad", "Multan", "Gujranwala", "Sialkot", "Bahawalpur"),
                "Sindh" to listOf("Karachi", "Hyderabad", "Sukkur", "Larkana"),
                "Islamabad Capital Territory" to listOf("Islamabad"),
                "Khyber Pakhtunkhwa" to listOf("Peshawar", "Abbottabad", "Mardan", "Swat"),
                "Balochistan" to listOf("Quetta", "Gwadar"),
            ),
        ),
        CountryLocation(
            name = "Bangladesh",
            isoCode = "BD",
            dialCode = "+880",
            flag = "🇧🇩",
            statesAndCities = linkedMapOf(
                "Dhaka Division" to listOf("Dhaka", "Narayanganj", "Gazipur"),
                "Chattogram Division" to listOf("Chattogram", "Cox's Bazar", "Cumilla"),
                "Sylhet Division" to listOf("Sylhet", "Moulvibazar"),
                "Rajshahi Division" to listOf("Rajshahi", "Bogura"),
                "Khulna Division" to listOf("Khulna", "Jessore"),
            ),
        ),
        CountryLocation(
            name = "Malaysia",
            isoCode = "MY",
            dialCode = "+60",
            flag = "🇲🇾",
            statesAndCities = linkedMapOf(
                "Kuala Lumpur" to listOf("Kuala Lumpur", "Putrajaya"),
                "Selangor" to listOf("Shah Alam", "Petaling Jaya", "Subang Jaya", "Cyberjaya", "Klang"),
                "Penang" to listOf("George Town", "Butterworth"),
                "Johor" to listOf("Johor Bahru", "Iskandar Puteri"),
                "Sabah & Sarawak" to listOf("Kota Kinabalu", "Kuching"),
            ),
        ),
        CountryLocation(
            name = "Singapore",
            isoCode = "SG",
            dialCode = "+65",
            flag = "🇸🇬",
            statesAndCities = linkedMapOf(
                "Singapore" to listOf("Central Singapore", "Tampines", "Woodlands", "Jurong East", "Bedok", "Geylang"),
            ),
        ),
        CountryLocation(
            name = "Australia",
            isoCode = "AU",
            dialCode = "+61",
            flag = "🇦🇺",
            statesAndCities = linkedMapOf(
                "New South Wales" to listOf("Sydney", "Parramatta", "Lakemba", "Newcastle", "Wollongong"),
                "Victoria" to listOf("Melbourne", "Dandenong", "Geelong", "Broadmeadows"),
                "Queensland" to listOf("Brisbane", "Gold Coast", "Sunshine Coast"),
                "Western Australia" to listOf("Perth", "Fremantle"),
                "South Australia" to listOf("Adelaide"),
                "Australian Capital Territory" to listOf("Canberra"),
            ),
        ),
        CountryLocation(
            name = "New Zealand",
            isoCode = "NZ",
            dialCode = "+64",
            flag = "🇳🇿",
            statesAndCities = linkedMapOf(
                "Auckland" to listOf("Auckland", "Manukau"),
                "Wellington" to listOf("Wellington"),
                "Canterbury" to listOf("Christchurch"),
                "Waikato" to listOf("Hamilton"),
            ),
        ),
        CountryLocation(
            name = "Germany",
            isoCode = "DE",
            dialCode = "+49",
            flag = "🇩🇪",
            statesAndCities = linkedMapOf(
                "Berlin" to listOf("Berlin"),
                "Bavaria" to listOf("Munich", "Nuremberg", "Augsburg"),
                "Hesse" to listOf("Frankfurt", "Wiesbaden", "Darmstadt"),
                "North Rhine-Westphalia" to listOf("Cologne", "Düsseldorf", "Dortmund", "Essen", "Bonn"),
                "Baden-Württemberg" to listOf("Stuttgart", "Heidelberg", "Karlsruhe"),
                "Hamburg" to listOf("Hamburg"),
            ),
        ),
        CountryLocation(
            name = "France",
            isoCode = "FR",
            dialCode = "+33",
            flag = "🇫🇷",
            statesAndCities = linkedMapOf(
                "Île-de-France" to listOf("Paris", "Saint-Denis", "Versailles"),
                "Auvergne-Rhône-Alpes" to listOf("Lyon", "Grenoble"),
                "Provence-Alpes-Côte d'Azur" to listOf("Marseille", "Nice"),
                "Occitanie" to listOf("Toulouse", "Montpellier"),
                "Grand Est" to listOf("Strasbourg"),
            ),
        ),
        CountryLocation(
            name = "Netherlands",
            isoCode = "NL",
            dialCode = "+31",
            flag = "🇳🇱",
            statesAndCities = linkedMapOf(
                "North Holland" to listOf("Amsterdam", "Haarlem"),
                "South Holland" to listOf("Rotterdam", "The Hague", "Leiden"),
                "Utrecht" to listOf("Utrecht"),
                "North Brabant" to listOf("Eindhoven"),
            ),
        ),
        CountryLocation(
            name = "Ireland",
            isoCode = "IE",
            dialCode = "+353",
            flag = "🇮🇪",
            statesAndCities = linkedMapOf(
                "Leinster" to listOf("Dublin", "Kilkenny"),
                "Munster" to listOf("Cork", "Limerick"),
                "Connacht" to listOf("Galway"),
            ),
        ),
        CountryLocation(
            name = "Sweden",
            isoCode = "SE",
            dialCode = "+46",
            flag = "🇸🇪",
            statesAndCities = linkedMapOf(
                "Stockholm County" to listOf("Stockholm", "Solna"),
                "Västra Götaland" to listOf("Gothenburg"),
                "Skåne" to listOf("Malmö", "Lund"),
            ),
        ),
        CountryLocation(
            name = "Norway",
            isoCode = "NO",
            dialCode = "+47",
            flag = "🇳🇴",
            statesAndCities = linkedMapOf(
                "Eastern Norway" to listOf("Oslo", "Drammen"),
                "Western Norway" to listOf("Bergen", "Stavanger"),
            ),
        ),
        CountryLocation(
            name = "Switzerland",
            isoCode = "CH",
            dialCode = "+41",
            flag = "🇨🇭",
            statesAndCities = linkedMapOf(
                "Zurich" to listOf("Zurich", "Winterthur"),
                "Geneva" to listOf("Geneva"),
                "Basel" to listOf("Basel"),
                "Bern" to listOf("Bern"),
            ),
        ),
        CountryLocation(
            name = "Italy",
            isoCode = "IT",
            dialCode = "+39",
            flag = "🇮🇹",
            statesAndCities = linkedMapOf(
                "Lombardy" to listOf("Milan", "Brescia"),
                "Lazio" to listOf("Rome"),
                "Piedmont" to listOf("Turin"),
                "Emilia-Romagna" to listOf("Bologna"),
            ),
        ),
        CountryLocation(
            name = "Spain",
            isoCode = "ES",
            dialCode = "+34",
            flag = "🇪🇸",
            statesAndCities = linkedMapOf(
                "Madrid" to listOf("Madrid"),
                "Catalonia" to listOf("Barcelona"),
                "Andalusia" to listOf("Granada", "Seville", "Cordoba", "Malaga"),
                "Valencia" to listOf("Valencia"),
            ),
        ),
        CountryLocation(
            name = "Turkey",
            isoCode = "TR",
            dialCode = "+90",
            flag = "🇹🇷",
            statesAndCities = linkedMapOf(
                "Marmara" to listOf("Istanbul", "Bursa", "Kocaeli"),
                "Central Anatolia" to listOf("Ankara", "Konya", "Kayseri"),
                "Aegean" to listOf("Izmir"),
                "Mediterranean" to listOf("Antalya", "Adana"),
            ),
        ),
        CountryLocation(
            name = "Egypt",
            isoCode = "EG",
            dialCode = "+20",
            flag = "🇪🇬",
            statesAndCities = linkedMapOf(
                "Cairo Governorate" to listOf("Cairo", "New Cairo", "Heliopolis"),
                "Giza Governorate" to listOf("Giza", "6th of October City"),
                "Alexandria" to listOf("Alexandria"),
                "Dakahlia" to listOf("Mansoura"),
            ),
        ),
        CountryLocation(
            name = "Jordan",
            isoCode = "JO",
            dialCode = "+962",
            flag = "🇯🇴",
            statesAndCities = linkedMapOf(
                "Amman" to listOf("Amman"),
                "Irbid" to listOf("Irbid"),
                "Zarqa" to listOf("Zarqa"),
                "Aqaba" to listOf("Aqaba"),
            ),
        ),
        CountryLocation(
            name = "Morocco",
            isoCode = "MA",
            dialCode = "+212",
            flag = "🇲🇦",
            statesAndCities = linkedMapOf(
                "Casablanca-Settat" to listOf("Casablanca"),
                "Rabat-Salé-Kénitra" to listOf("Rabat"),
                "Fès-Meknès" to listOf("Fez", "Meknes"),
                "Marrakesh-Safi" to listOf("Marrakesh"),
                "Tanger-Tetouan" to listOf("Tangier"),
            ),
        ),
        CountryLocation(
            name = "Indonesia",
            isoCode = "ID",
            dialCode = "+62",
            flag = "🇮🇩",
            statesAndCities = linkedMapOf(
                "Jakarta" to listOf("Jakarta", "South Jakarta", "Central Jakarta"),
                "West Java" to listOf("Bandung", "Bekasi", "Depok", "Bogor"),
                "East Java" to listOf("Surabaya", "Malang"),
                "Yogyakarta" to listOf("Yogyakarta"),
                "North Sumatra" to listOf("Medan"),
            ),
        ),
        CountryLocation(
            name = "South Africa",
            isoCode = "ZA",
            dialCode = "+27",
            flag = "🇿🇦",
            statesAndCities = linkedMapOf(
                "Gauteng" to listOf("Johannesburg", "Pretoria", "Sandton"),
                "Western Cape" to listOf("Cape Town", "Stellenbosch"),
                "KwaZulu-Natal" to listOf("Durban", "Pietermaritzburg"),
            ),
        ),
        CountryLocation(
            name = "Kenya",
            isoCode = "KE",
            dialCode = "+254",
            flag = "🇰🇪",
            statesAndCities = linkedMapOf(
                "Nairobi" to listOf("Nairobi"),
                "Mombasa" to listOf("Mombasa"),
                "Kisumu" to listOf("Kisumu"),
            ),
        ),
        CountryLocation(
            name = "Nigeria",
            isoCode = "NG",
            dialCode = "+234",
            flag = "🇳🇬",
            statesAndCities = linkedMapOf(
                "Lagos" to listOf("Lagos", "Ikeja"),
                "Federal Capital Territory" to listOf("Abuja"),
                "Kano" to listOf("Kano"),
                "Oyo" to listOf("Ibadan"),
            ),
        ),
        CountryLocation(
            name = "Sri Lanka",
            isoCode = "LK",
            dialCode = "+94",
            flag = "🇱🇰",
            statesAndCities = linkedMapOf(
                "Western Province" to listOf("Colombo", "Dehiwala"),
                "Central Province" to listOf("Kandy"),
                "Eastern Province" to listOf("Trincomalee", "Batticaloa"),
            ),
        ),
        CountryLocation(
            name = "Nepal",
            isoCode = "NP",
            dialCode = "+977",
            flag = "🇳🇵",
            statesAndCities = linkedMapOf(
                "Bagmati" to listOf("Kathmandu", "Lalitpur"),
                "Madhesh" to listOf("Birgunj", "Janakpur"),
                "Lumbini" to listOf("Nepalgunj", "Butwal"),
            ),
        ),
        CountryLocation(
            name = "Japan",
            isoCode = "JP",
            dialCode = "+81",
            flag = "🇯🇵",
            statesAndCities = linkedMapOf(
                "Kanto" to listOf("Tokyo", "Yokohama", "Chiba"),
                "Kansai" to listOf("Osaka", "Kyoto", "Kobe"),
                "Chubu" to listOf("Nagoya"),
            ),
        ),
        CountryLocation(
            name = "South Korea",
            isoCode = "KR",
            dialCode = "+82",
            flag = "🇰🇷",
            statesAndCities = linkedMapOf(
                "Seoul Capital Area" to listOf("Seoul", "Incheon", "Suwon"),
                "Yeongnam" to listOf("Busan", "Daegu"),
            ),
        ),
        CountryLocation(
            name = "China",
            isoCode = "CN",
            dialCode = "+86",
            flag = "🇨🇳",
            statesAndCities = linkedMapOf(
                "Beijing & Shanghai" to listOf("Beijing", "Shanghai"),
                "Guangdong" to listOf("Guangzhou", "Shenzhen"),
                "Zhejiang" to listOf("Hangzhou", "Yiwu"),
            ),
        ),
        CountryLocation(
            name = "Belgium",
            isoCode = "BE",
            dialCode = "+32",
            flag = "🇧🇪",
            statesAndCities = linkedMapOf(
                "Brussels" to listOf("Brussels"),
                "Flanders" to listOf("Antwerp", "Ghent"),
                "Wallonia" to listOf("Liège"),
            ),
        ),
        CountryLocation(
            name = "Austria",
            isoCode = "AT",
            dialCode = "+43",
            flag = "🇦🇹",
            statesAndCities = linkedMapOf(
                "Vienna" to listOf("Vienna"),
                "Styria" to listOf("Graz"),
                "Salzburg" to listOf("Salzburg"),
            ),
        ),
        CountryLocation(
            name = "Denmark",
            isoCode = "DK",
            dialCode = "+45",
            flag = "🇩🇰",
            statesAndCities = linkedMapOf(
                "Capital Region" to listOf("Copenhagen"),
                "Central Denmark" to listOf("Aarhus"),
                "Southern Denmark" to listOf("Odense"),
            ),
        ),
        CountryLocation(
            name = "Finland",
            isoCode = "FI",
            dialCode = "+358",
            flag = "🇫🇮",
            statesAndCities = linkedMapOf(
                "Uusimaa" to listOf("Helsinki", "Espoo"),
                "Pirkanmaa" to listOf("Tampere"),
            ),
        ),
        CountryLocation(
            name = "Poland",
            isoCode = "PL",
            dialCode = "+48",
            flag = "🇵🇱",
            statesAndCities = linkedMapOf(
                "Masovia" to listOf("Warsaw"),
                "Lesser Poland" to listOf("Krakow"),
                "Lower Silesia" to listOf("Wroclaw"),
            ),
        ),
        CountryLocation(
            name = "Portugal",
            isoCode = "PT",
            dialCode = "+351",
            flag = "🇵🇹",
            statesAndCities = linkedMapOf(
                "Lisbon" to listOf("Lisbon"),
                "Porto" to listOf("Porto"),
            ),
        ),
        CountryLocation(
            name = "Russia",
            isoCode = "RU",
            dialCode = "+7",
            flag = "🇷🇺",
            statesAndCities = linkedMapOf(
                "Central" to listOf("Moscow"),
                "Northwestern" to listOf("Saint Petersburg"),
                "Tatarstan" to listOf("Kazan"),
            ),
        ),
        CountryLocation(
            name = "Uzbekistan",
            isoCode = "UZ",
            dialCode = "+998",
            flag = "🇺🇿",
            statesAndCities = linkedMapOf(
                "Tashkent" to listOf("Tashkent"),
                "Samarkand" to listOf("Samarkand"),
                "Bukhara" to listOf("Bukhara"),
            ),
        ),
        CountryLocation(
            name = "Kazakhstan",
            isoCode = "KZ",
            dialCode = "+7",
            flag = "🇰🇿",
            statesAndCities = linkedMapOf(
                "Almaty" to listOf("Almaty"),
                "Astana" to listOf("Astana"),
            ),
        ),
        CountryLocation(
            name = "Azerbaijan",
            isoCode = "AZ",
            dialCode = "+994",
            flag = "🇦🇿",
            statesAndCities = linkedMapOf(
                "Baku" to listOf("Baku"),
                "Ganja" to listOf("Ganja"),
            ),
        ),
        CountryLocation(
            name = "Algeria",
            isoCode = "DZ",
            dialCode = "+213",
            flag = "🇩🇿",
            statesAndCities = linkedMapOf(
                "Algiers" to listOf("Algiers"),
                "Oran" to listOf("Oran"),
                "Constantine" to listOf("Constantine"),
            ),
        ),
        CountryLocation(
            name = "Tunisia",
            isoCode = "TN",
            dialCode = "+216",
            flag = "🇹🇳",
            statesAndCities = linkedMapOf(
                "Tunis" to listOf("Tunis"),
                "Sfax" to listOf("Sfax"),
                "Sousse" to listOf("Sousse"),
            ),
        ),
        CountryLocation(
            name = "Lebanon",
            isoCode = "LB",
            dialCode = "+961",
            flag = "🇱🇧",
            statesAndCities = linkedMapOf(
                "Beirut" to listOf("Beirut"),
                "North Governorate" to listOf("Tripoli"),
                "South Governorate" to listOf("Sidon"),
            ),
        ),
        CountryLocation(
            name = "Iraq",
            isoCode = "IQ",
            dialCode = "+964",
            flag = "🇮🇶",
            statesAndCities = linkedMapOf(
                "Baghdad" to listOf("Baghdad"),
                "Basra" to listOf("Basra"),
                "Erbil" to listOf("Erbil"),
            ),
        ),
        CountryLocation(
            name = "Afghanistan",
            isoCode = "AF",
            dialCode = "+93",
            flag = "🇦🇫",
            statesAndCities = linkedMapOf(
                "Kabul" to listOf("Kabul"),
                "Herat" to listOf("Herat"),
                "Balkh" to listOf("Mazar-i-Sharif"),
            ),
        ),
        CountryLocation(
            name = "Maldives",
            isoCode = "MV",
            dialCode = "+960",
            flag = "🇲🇻",
            statesAndCities = linkedMapOf(
                "Malé" to listOf("Malé", "Hulhumalé"),
                "Addu" to listOf("Addu City"),
            ),
        ),
        CountryLocation(
            name = "Brunei",
            isoCode = "BN",
            dialCode = "+673",
            flag = "🇧🇳",
            statesAndCities = linkedMapOf(
                "Brunei-Muara" to listOf("Bandar Seri Begawan"),
                "Belait" to listOf("Kuala Belait"),
            ),
        ),
        CountryLocation(
            name = "Thailand",
            isoCode = "TH",
            dialCode = "+66",
            flag = "🇹🇭",
            statesAndCities = linkedMapOf(
                "Bangkok" to listOf("Bangkok"),
                "Southern Thailand" to listOf("Phuket", "Hat Yai", "Krabi"),
                "Northern Thailand" to listOf("Chiang Mai"),
            ),
        ),
        CountryLocation(
            name = "Philippines",
            isoCode = "PH",
            dialCode = "+63",
            flag = "🇵🇭",
            statesAndCities = linkedMapOf(
                "Metro Manila" to listOf("Manila", "Makati", "Quezon City"),
                "Mindanao" to listOf("Davao City", "Zamboanga City"),
                "Visayas" to listOf("Cebu City"),
            ),
        ),
        CountryLocation(
            name = "Tanzania",
            isoCode = "TZ",
            dialCode = "+255",
            flag = "🇹🇿",
            statesAndCities = linkedMapOf(
                "Dar es Salaam" to listOf("Dar es Salaam"),
                "Zanzibar" to listOf("Zanzibar City"),
                "Arusha" to listOf("Arusha"),
            ),
        ),
        CountryLocation(
            name = "Uganda",
            isoCode = "UG",
            dialCode = "+256",
            flag = "🇺🇬",
            statesAndCities = linkedMapOf(
                "Central" to listOf("Kampala", "Entebbe"),
                "Eastern" to listOf("Jinja"),
            ),
        ),
        CountryLocation(
            name = "Mauritius",
            isoCode = "MU",
            dialCode = "+230",
            flag = "🇲🇺",
            statesAndCities = linkedMapOf(
                "Port Louis" to listOf("Port Louis"),
                "Plaines Wilhems" to listOf("Curepipe", "Quatre Bornes"),
            ),
        ),
        CountryLocation(
            name = "Brazil",
            isoCode = "BR",
            dialCode = "+55",
            flag = "🇧🇷",
            statesAndCities = linkedMapOf(
                "São Paulo" to listOf("São Paulo", "Campinas"),
                "Rio de Janeiro" to listOf("Rio de Janeiro"),
                "Paraná" to listOf("Curitiba", "Foz do Iguaçu"),
            ),
        ),
        CountryLocation(
            name = "Mexico",
            isoCode = "MX",
            dialCode = "+52",
            flag = "🇲🇽",
            statesAndCities = linkedMapOf(
                "Mexico City" to listOf("Mexico City"),
                "Nuevo León" to listOf("Monterrey"),
                "Jalisco" to listOf("Guadalajara"),
            ),
        ),
        CountryLocation(
            name = "Argentina",
            isoCode = "AR",
            dialCode = "+54",
            flag = "🇦🇷",
            statesAndCities = linkedMapOf(
                "Buenos Aires" to listOf("Buenos Aires"),
                "Córdoba" to listOf("Córdoba"),
            ),
        ),
        CountryLocation(
            name = "Bosnia & Herzegovina",
            isoCode = "BA",
            dialCode = "+387",
            flag = "🇧🇦",
            statesAndCities = linkedMapOf(
                "Federation" to listOf("Sarajevo", "Mostar", "Tuzla"),
            ),
        ),
        CountryLocation(
            name = "Fiji",
            isoCode = "FJ",
            dialCode = "+679",
            flag = "🇫🇯",
            statesAndCities = linkedMapOf(
                "Central & Western" to listOf("Suva", "Nadi", "Lautoka"),
            ),
        ),
    )

    private val countryByNameMap: Map<String, CountryLocation> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        ALL_COUNTRIES.associateBy { it.name.lowercase() }
    }

    private val countryByDialCodeMap: Map<String, CountryLocation> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val map = LinkedHashMap<String, CountryLocation>(ALL_COUNTRIES.size)
        ALL_COUNTRIES.forEach { country -> map.putIfAbsent(country.dialCode, country) }
        map
    }

    private val distinctDialCodesDescending: List<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        ALL_COUNTRIES.map { it.dialCode }.distinct().sortedByDescending { it.length }
    }

    val COUNTRY_NAMES: List<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        ALL_COUNTRIES.map { it.name }
    }
    val countryNames: List<String> get() = COUNTRY_NAMES

    fun findCountry(name: String): CountryLocation? =
        countryByNameMap[name.trim().lowercase()]

    fun countryForName(name: String): CountryLocation? = findCountry(name)

    fun statesForCountry(countryName: String): List<String> {
        val country = findCountry(countryName) ?: return emptyList()
        return country.statesAndCities.keys.toList()
    }

    fun citiesForState(countryName: String, stateName: String): List<String> {
        val country = findCountry(countryName) ?: return emptyList()
        return country.statesAndCities[stateName]
            ?: country.statesAndCities.entries
                .firstOrNull { it.key.equals(stateName, ignoreCase = true) }
                ?.value
            ?: country.statesAndCities.values.flatten().distinct()
    }

    fun citiesFor(countryName: String, stateName: String): List<String> =
        citiesForState(countryName, stateName)

    fun allCitiesForCountry(countryName: String): List<String> {
        val country = findCountry(countryName) ?: return emptyList()
        return country.statesAndCities.values.flatten().distinct()
    }

    fun searchCountries(query: String): List<CountryLocation> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return ALL_COUNTRIES
        return ALL_COUNTRIES.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.dialCode.contains(trimmed, ignoreCase = true) ||
                it.isoCode.contains(trimmed, ignoreCase = true)
        }
    }

    fun countryForDialCode(dialCode: String): CountryLocation =
        countryByDialCodeMap[dialCode] ?: ALL_COUNTRIES.first()

    /**
     * Splits an E.164 or raw international phone number into (dialCode, localDigits),
     * matching the longest known calling code from ALL_COUNTRIES before falling back.
     */
    fun splitInternationalPhone(
        rawPhone: String?,
        fallbackDialCode: String = "+91",
    ): Pair<String, String> {
        val cleaned = rawPhone?.trim().orEmpty().filter { it.isDigit() || it == '+' }
        val normalizedFallback = fallbackDialCode.trim().ifBlank { "+91" }
        if (cleaned.isEmpty()) return normalizedFallback to ""

        if (cleaned.startsWith("+")) {
            val matchedCode = distinctDialCodesDescending.firstOrNull { cleaned.startsWith(it) }
            if (matchedCode != null) {
                val local = cleaned.removePrefix(matchedCode).filter { it.isDigit() }
                return matchedCode to local
            }
        }
        return normalizedFallback to cleaned.filter { it.isDigit() }
    }

    val NATIONALITY_OPTIONS: List<String> = listOf(
        "Indian",
        "Emirati / NRI",
        "Saudi",
        "British",
        "American",
        "Canadian",
        "Pakistani",
        "Bangladeshi",
        "Malaysian",
        "Indonesian",
        "Other",
    )

    val MOTHER_TONGUE_OPTIONS: List<String> = listOf(
        "Urdu",
        "Hindi",
        "Dakhni",
        "Arabic",
        "English",
        "Gujarati",
        "Tamil",
        "Bengali",
        "Marathi",
        "Malayalam",
        "Punjabi",
        "Other",
    )

    val ETHNICITY_OPTIONS: List<String> = listOf(
        "North Indian / South Asian",
        "South Indian / Deccani",
        "Gujarati",
        "Bengali",
        "British Asian",
        "South Asian / NRI",
        "Arab",
        "Other",
    )

    val CASTE_OPTIONS: List<String> = listOf(
        "Siddiqui",
        "Khan",
        "Sheikh",
        "Ansari",
        "Syed",
        "Rizvi",
        "Qureshi",
        "Mirza",
        "Farooqui",
        "Malik",
        "Haque",
        "Patel",
        "Prefer Not to Say",
    )

    val EDUCATION_FILTER_OPTIONS: List<String> = listOf(
        "Doctorate / PhD",
        "Medical / MBBS / MD / BDS",
        "Masters / MBA / M.Tech / MSc",
        "Engineering / B.Tech",
        "Law / LLB",
        "CA / Finance / CPA",
        "Graduate / Bachelors",
        "Alim / Hafiz",
    )

    fun parseHeightToCm(raw: String?): Int {
        if (raw.isNullOrBlank()) return 168
        val cleaned = raw.trim().lowercase()
        val ftIn = Regex("(\\d+)\\s*(?:ft|')\\s*(\\d+)?").find(cleaned)
        if (ftIn != null) {
            val feet = ftIn.groupValues[1].toIntOrNull() ?: 5
            val inches = ftIn.groupValues.getOrNull(2)?.toIntOrNull() ?: 6
            return ((feet * 12 + inches) * 2.54).toInt().coerceIn(130, 220)
        }
        val cmMatch = Regex("(\\d{3})\\s*cm").find(cleaned)
        if (cmMatch != null) {
            return cmMatch.groupValues[1].toIntOrNull()?.coerceIn(130, 220) ?: 168
        }
        return 168
    }

    fun formatHeightRangeEndpoint(cm: Int, isMin: Boolean): Pair<String, String> {
        if (isMin && cm <= 137) return "Min Below 4ft 6in" to "Min Below 137 cm"
        if (!isMin && cm >= 188) return "Max Above 6ft 2in" to "Max Above 188 cm"
        val totalInches = kotlin.math.round(cm / 2.54).toInt()
        val feet = totalInches / 12
        val inches = totalInches % 12
        val prefix = if (isMin) "Min" else "Max"
        return "$prefix ${feet}ft ${inches}in" to "$prefix $cm cm"
    }
}
