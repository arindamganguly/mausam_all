package com.example.utils

data class LocationGeoItem(
    val city: String,
    val district: String,
    val state: String,
    val country: String = "India",
    val latitude: Double,
    val longitude: Double,
    val defaultTemp: Int = 31,
    val condition: String = "Sunny"
)

object IndianLocations {
    val STATES_WITH_DISTRICTS = mapOf(
        "West Bengal" to listOf("Kolkata", "Howrah", "North 24 Parganas", "South 24 Parganas", "Darjeeling", "Siliguri", "Hooghly", "Purba Medinipur", "Paschim Medinipur", "Burdwan", "Malda", "Murshidabad", "Jalpaiguri", "Nadia"),
        "Maharashtra" to listOf("Mumbai", "Pune", "Nagpur", "Thane", "Nashik", "Aurangabad", "Solapur", "Amravati", "Kolhapur", "Navi Mumbai"),
        "Delhi" to listOf("Central Delhi", "New Delhi", "North Delhi", "South Delhi", "East Delhi", "West Delhi", "Dwarka"),
        "Karnataka" to listOf("Bengaluru Urban", "Bengaluru Rural", "Mysuru", "Mangaluru", "Hubballi", "Belagavi", "Udupi", "Shivamogga"),
        "Tamil Nadu" to listOf("Chennai", "Coimbatore", "Madurai", "Tiruchirappalli", "Salem", "Tirunelveli", "Vellore", "Erode"),
        "Telangana" to listOf("Hyderabad", "Warangal", "Nizamabad", "Karimnagar", "Khammam", "Secunderabad"),
        "Gujarat" to listOf("Ahmedabad", "Surat", "Vadodara", "Rajkot", "Bhavnagar", "Jamnagar", "Gandhinagar", "Kutch"),
        "Uttar Pradesh" to listOf("Lucknow", "Kanpur", "Varanasi", "Agra", "Noida", "Prayagraj", "Ghaziabad", "Meerut", "Gorakhpur", "Bareilly"),
        "Rajasthan" to listOf("Jaipur", "Jodhpur", "Udaipur", "Kota", "Bikaner", "Ajmer", "Pushkar", "Jaisalmer"),
        "Kerala" to listOf("Thiruvananthapuram", "Kochi", "Kozhikode", "Thrissur", "Kollam", "Alappuzha", "Kannur", "Wayanad"),
        "Bihar" to listOf("Patna", "Gaya", "Bhagalpur", "Muzaffarpur", "Darbhanga", "Purnia"),
        "Assam" to listOf("Guwahati", "Dibrugarh", "Silchar", "Jorhat", "Nagaon", "Tezpur"),
        "Odisha" to listOf("Bhubaneswar", "Cuttack", "Rourkela", "Puri", "Sambalpur", "Balasore"),
        "Punjab" to listOf("Ludhiana", "Amritsar", "Jalandhar", "Patiala", "Bathinda", "Mohali"),
        "Haryana" to listOf("Gurugram", "Faridabad", "Panipat", "Ambala", "Karnal", "Hisar"),
        "Madhya Pradesh" to listOf("Bhopal", "Indore", "Gwalior", "Jabalpur", "Ujjain"),
        "Andhra Pradesh" to listOf("Visakhapatnam", "Vijayawada", "Guntur", "Nellore", "Tirupati", "Kurnool"),
        "Jammu and Kashmir" to listOf("Srinagar", "Jammu", "Anantnag", "Baramulla", "Udhampur"),
        "Goa" to listOf("North Goa", "South Goa", "Panaji", "Margao", "Vasco da Gama"),
        "Uttarakhand" to listOf("Dehradun", "Haridwar", "Rishikesh", "Nainital", "Roorkee"),
        "Himachal Pradesh" to listOf("Shimla", "Manali", "Dharamshala", "Kullu", "Mandi")
    )

    val INDIAN_STATES: List<String> = STATES_WITH_DISTRICTS.keys.toList().sorted()

    fun getDistrictsForState(state: String): List<String> {
        return STATES_WITH_DISTRICTS[state] ?: listOf("Central", "North", "South", "East", "West")
    }

    val POPULAR_LOCATIONS = listOf(
        LocationGeoItem("Kolkata", "Kolkata", "West Bengal", "India", 22.5726, 88.3639, 32, "Sunny"),
        LocationGeoItem("Mumbai", "Mumbai", "Maharashtra", "India", 19.0760, 72.8777, 30, "Humid"),
        LocationGeoItem("New Delhi", "New Delhi", "Delhi", "India", 28.6139, 77.2090, 34, "Hazy"),
        LocationGeoItem("Bengaluru", "Bengaluru Urban", "Karnataka", "India", 12.9716, 77.5946, 26, "Pleasant"),
        LocationGeoItem("Chennai", "Chennai", "Tamil Nadu", "India", 13.0827, 80.2707, 33, "Hot"),
        LocationGeoItem("Hyderabad", "Hyderabad", "Telangana", "India", 17.3850, 78.4867, 31, "Partly Cloudy"),
        LocationGeoItem("Ahmedabad", "Ahmedabad", "Gujarat", "India", 23.0225, 72.5714, 35, "Clear"),
        LocationGeoItem("Pune", "Pune", "Maharashtra", "India", 18.5204, 73.8567, 28, "Breezy"),
        LocationGeoItem("Jaipur", "Jaipur", "Rajasthan", "India", 26.9124, 75.7873, 33, "Dry & Sunny"),
        LocationGeoItem("Lucknow", "Lucknow", "Uttar Pradesh", "India", 26.8467, 80.9462, 32, "Clear"),
        LocationGeoItem("Patna", "Patna", "Bihar", "India", 25.5941, 85.1376, 31, "Partly Cloudy"),
        LocationGeoItem("Bhubaneswar", "Bhubaneswar", "Odisha", "India", 20.2961, 85.8245, 33, "Humid"),
        LocationGeoItem("Guwahati", "Guwahati", "Assam", "India", 26.1445, 91.7362, 28, "Cloudy"),
        LocationGeoItem("Srinagar", "Srinagar", "Jammu and Kashmir", "India", 34.0837, 74.7973, 18, "Cool"),
        LocationGeoItem("Kochi", "Kochi", "Kerala", "India", 9.9312, 76.2673, 29, "Scattered Rain"),
        LocationGeoItem("Darjeeling", "Darjeeling", "West Bengal", "India", 27.0410, 88.2663, 16, "Misty"),
        LocationGeoItem("Chandigarh", "Chandigarh", "Punjab", "India", 30.7333, 76.7794, 30, "Sunny")
    )

    fun searchLocations(query: String): List<LocationGeoItem> {
        if (query.isBlank()) return POPULAR_LOCATIONS.take(6)
        val q = query.trim().lowercase()
        return POPULAR_LOCATIONS.filter {
            it.city.lowercase().contains(q) ||
            it.district.lowercase().contains(q) ||
            it.state.lowercase().contains(q)
        }
    }
}
