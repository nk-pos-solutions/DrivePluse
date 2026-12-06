package com.example.data.model

import androidx.compose.ui.graphics.Color

data class VehicleColorOption(
    val name: String,
    val hex: Long, // 0L represents Factory Original
    val color: Color
)

fun marketColorsForVehicle(vehicleName: String): List<VehicleColorOption> {
    val lower = vehicleName.lowercase()
    return when {
        "kwid" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFB8BFC5)),
            VehicleColorOption("Fiery Red", 0xFFC41230, Color(0xFFC41230)),
            VehicleColorOption("Electric Blue", 0xFF1B6CB0, Color(0xFF1B6CB0)),
            VehicleColorOption("Moonlight Silver", 0xFFD1D5DB, Color(0xFFD1D5DB)),
            VehicleColorOption("Outback Bronze", 0xFF78543B, Color(0xFF78543B)),
            VehicleColorOption("Zanskar Blue", 0xFF254B77, Color(0xFF254B77)),
            VehicleColorOption("Ice Cool White", 0xFFF5F6F8, Color(0xFFF5F6F8))
        )
        "seal" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFF99B5C8)),
            VehicleColorOption("Arctic Blue", 0xFF6BA4C8, Color(0xFF6BA4C8)),
            VehicleColorOption("Aurora White", 0xFFF4F6F9, Color(0xFFF4F6F9)),
            VehicleColorOption("Atlantis Grey", 0xFF4B535C, Color(0xFF4B535C)),
            VehicleColorOption("Cosmos Black", 0xFF18191B, Color(0xFF18191B)),
            VehicleColorOption("Courtyard Green", 0xFF2B5248, Color(0xFF2B5248))
        )
        "atto" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFF0F84A6)),
            VehicleColorOption("Surf Blue", 0xFF0E87A4, Color(0xFF0E87A4)),
            VehicleColorOption("Parkour Red", 0xFFB91C28, Color(0xFFB91C28)),
            VehicleColorOption("Ski White", 0xFFF5F6F8, Color(0xFFF5F6F8)),
            VehicleColorOption("Boulder Grey", 0xFF6B7280, Color(0xFF6B7280)),
            VehicleColorOption("Forest Green", 0xFF22543D, Color(0xFF22543D))
        )
        "leaf" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFF5F6F8)),
            VehicleColorOption("Pearl White", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Super Black", 0xFF111827, Color(0xFF111827)),
            VehicleColorOption("Deep Ocean Blue", 0xFF1E3A8A, Color(0xFF1E3A8A)),
            VehicleColorOption("Scarlet Ember", 0xFF991B1B, Color(0xFF991B1B)),
            VehicleColorOption("Gun Metallic", 0xFF475569, Color(0xFF475569))
        )
        "aqua" in lower || "prius" in lower || "axio" in lower || "allion" in lower || "premio" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFBCC0C4)),
            VehicleColorOption("Emotional Red", 0xFFB31B2B, Color(0xFFB31B2B)),
            VehicleColorOption("Super White", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Silver Metallic", 0xFFCBD5E1, Color(0xFFCBD5E1)),
            VehicleColorOption("Attitude Black", 0xFF0F172A, Color(0xFF0F172A)),
            VehicleColorOption("Dark Blue Mica", 0xFF1E3A5F, Color(0xFF1E3A5F)),
            VehicleColorOption("Clear Emerald", 0xFF166534, Color(0xFF166534)),
            VehicleColorOption("Brass Gold", 0xFFA17C38, Color(0xFFA17C38))
        )
        "fit" in lower || "grace" in lower || "vezel" in lower || "civic" in lower || "cr-v" in lower || "crv" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFF6F7F9)),
            VehicleColorOption("Premium Crystal Red", 0xFFA01B2E, Color(0xFFA01B2E)),
            VehicleColorOption("Platinum White Pearl", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Midnight Blue Beam", 0xFF172554, Color(0xFF172554)),
            VehicleColorOption("Crystal Black Pearl", 0xFF020617, Color(0xFF020617)),
            VehicleColorOption("Meteoroid Grey", 0xFF475569, Color(0xFF475569)),
            VehicleColorOption("Brilliant Sporty Blue", 0xFF1D4ED8, Color(0xFF1D4ED8))
        )
        "wagonr" in lower || "wagon r" in lower || "spacia" in lower || "hustler" in lower || "every" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFCBD5E1)),
            VehicleColorOption("Phoenix Red", 0xFFDC2626, Color(0xFFDC2626)),
            VehicleColorOption("Brisk Blue", 0xFF0284C7, Color(0xFF0284C7)),
            VehicleColorOption("Chiffon Ivory", 0xFFD8CFB5, Color(0xFFD8CFB5)),
            VehicleColorOption("Pure White", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Cool Khaki", 0xFF4D5B42, Color(0xFF4D5B42)),
            VehicleColorOption("Bluish Black", 0xFF0F172A, Color(0xFF0F172A)),
            VehicleColorOption("Active Yellow", 0xFFEAB308, Color(0xFFEAB308))
        )
        "swift" in lower || "alto" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFB91C1C)),
            VehicleColorOption("Burning Red", 0xFFDC2626, Color(0xFFDC2626)),
            VehicleColorOption("Speedy Blue", 0xFF1D4ED8, Color(0xFF1D4ED8)),
            VehicleColorOption("Pure White", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Premium Silver", 0xFF94A3B8, Color(0xFF94A3B8)),
            VehicleColorOption("Super Black", 0xFF020617, Color(0xFF020617)),
            VehicleColorOption("Flame Orange", 0xFFEA580C, Color(0xFFEA580C))
        )
        "c-hr" in lower || "chr" in lower || "raize" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFE11D48)),
            VehicleColorOption("Radiant Green", 0xFF16A34A, Color(0xFF16A34A)),
            VehicleColorOption("Emotional Red", 0xFFDC2626, Color(0xFFDC2626)),
            VehicleColorOption("Turquoise Blue", 0xFF0284C7, Color(0xFF0284C7)),
            VehicleColorOption("Metal Stream", 0xFF64748B, Color(0xFF64748B)),
            VehicleColorOption("White Pearl", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Black Mica", 0xFF0F172A, Color(0xFF0F172A)),
            VehicleColorOption("Mustard Yellow", 0xFFCA8A04, Color(0xFFCA8A04))
        )
        "land cruiser" in lower || "prado" in lower || "hilux" in lower || "hiace" in lower || "caravan" in lower || "x-trail" in lower || "xtrail" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFF1F5F9)),
            VehicleColorOption("White Pearl", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Attitude Black", 0xFF0F172A, Color(0xFF0F172A)),
            VehicleColorOption("Silver Metallic", 0xFF94A3B8, Color(0xFF94A3B8)),
            VehicleColorOption("Dark Grey", 0xFF475569, Color(0xFF475569)),
            VehicleColorOption("Bronze Metallic", 0xFF78543B, Color(0xFF78543B)),
            VehicleColorOption("Nebula Blue", 0xFF1E3A8A, Color(0xFF1E3A8A))
        )
        "mira" in lower || "tanto" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFCBD5E1)),
            VehicleColorOption("Cotton Ivory", 0xFFE2D9C8, Color(0xFFE2D9C8)),
            VehicleColorOption("Sky Blue", 0xFF38BDF8, Color(0xFF38BDF8)),
            VehicleColorOption("Bright Silver", 0xFF94A3B8, Color(0xFF94A3B8)),
            VehicleColorOption("Plum Brown", 0xFF583B3B, Color(0xFF583B3B)),
            VehicleColorOption("Pearl White", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Black Mica", 0xFF1E293B, Color(0xFF1E293B))
        )
        "panda" in lower || "kyron" in lower || "rexton" in lower -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFDC2626)),
            VehicleColorOption("Passion Red", 0xFFDC2626, Color(0xFFDC2626)),
            VehicleColorOption("Sunlight Orange", 0xFFF97316, Color(0xFFF97316)),
            VehicleColorOption("Pure White", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Metallic Silver", 0xFF94A3B8, Color(0xFF94A3B8)),
            VehicleColorOption("Panther Black", 0xFF1E293B, Color(0xFF1E293B)),
            VehicleColorOption("Royal Navy", 0xFF1E3A8A, Color(0xFF1E3A8A))
        )
        else -> listOf(
            VehicleColorOption("Factory Original", 0L, Color(0xFFBCC0C4)),
            VehicleColorOption("Pearl White", 0xFFF8FAFC, Color(0xFFF8FAFC)),
            VehicleColorOption("Midnight Black", 0xFF0F172A, Color(0xFF0F172A)),
            VehicleColorOption("Ruby Red", 0xFFDC2626, Color(0xFFDC2626)),
            VehicleColorOption("Sapphire Blue", 0xFF1D4ED8, Color(0xFF1D4ED8)),
            VehicleColorOption("Titanium Silver", 0xFF94A3B8, Color(0xFF94A3B8)),
            VehicleColorOption("Forest Green", 0xFF15803D, Color(0xFF15803D))
        )
    }
}
