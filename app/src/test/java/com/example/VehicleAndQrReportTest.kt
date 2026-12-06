package com.example

import com.example.data.export.QrLocalReportServer
import com.example.data.model.DriveModePreference
import com.example.data.model.DriverProfile
import com.example.data.model.EnergyCategory
import com.example.data.model.FuelAnalytics
import com.example.data.model.FuelGrade
import com.example.data.model.FuelLog
import com.example.data.model.PowertrainType
import com.example.data.model.SRI_LANKAN_VEHICLE_BRANDS
import com.example.data.model.TelemetryCacheEntity
import com.example.data.model.TripRecord
import com.example.data.model.UnitSystem
import com.example.data.model.VehicleBodyStyle
import com.example.data.model.VehicleProfile
import com.example.data.model.modelsForBrand
import com.example.data.model.resolveVehicleBodyStyle
import com.example.data.model.resolveVehiclePreset
import com.example.location.TelemetryTracker
import com.example.ui.components.QrReportExporter
import com.example.ui.components.VehicleHeadlightStyle
import com.example.ui.components.VehicleTaillightStyle
import com.example.ui.components.computeEngineEfficiencyMetrics
import com.example.ui.components.resolveVehicleVisualSignature
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

class VehicleAndQrReportTest {

    @Test
    fun `brand and model catalog includes requested brands and models`() {
        assertTrue(
            SRI_LANKAN_VEHICLE_BRANDS.containsAll(
                listOf("Renault", "Micro", "Daihatsu", "Toyota", "Suzuki", "Honda")
            )
        )

        val renaultModels = modelsForBrand("Renault").map { it.model }
        assertTrue("Kwid" in renaultModels)

        val microModels = modelsForBrand("Micro").map { it.model }
        assertTrue("Panda" in microModels)
        assertTrue("Panda Cross" in microModels)

        val daihatsuModels = modelsForBrand("Daihatsu").map { it.model }
        assertTrue("Mira" in daihatsuModels)

        assertEquals(VehicleBodyStyle.HATCHBACK, resolveVehicleBodyStyle("Renault Kwid"))
        assertEquals(VehicleBodyStyle.HATCHBACK, resolveVehicleBodyStyle("Micro Panda"))
        assertEquals(VehicleBodyStyle.CROSSOVER, resolveVehicleBodyStyle("Micro Panda Cross"))
        assertEquals(VehicleBodyStyle.HATCHBACK, resolveVehicleBodyStyle("Daihatsu Mira"))
        assertEquals(VehicleBodyStyle.TALL_WAGON, resolveVehicleBodyStyle("Suzuki WagonR"))
        assertEquals(VehicleBodyStyle.SEDAN, resolveVehicleBodyStyle("Toyota Premio"))
        assertEquals(VehicleBodyStyle.SUV_4X4, resolveVehicleBodyStyle("Toyota Land Cruiser"))
        assertEquals(VehicleBodyStyle.PICKUP, resolveVehicleBodyStyle("Toyota Hilux"))
        assertEquals(VehicleBodyStyle.VAN, resolveVehicleBodyStyle("Toyota KDH"))
        assertNotNull(resolveVehiclePreset("Renault Kwid"))
    }

    @Test
    fun `fuel report categorizes by date with full details and encodes valid QR matrix`() {
        val profile = VehicleProfile(
            vehicleName = "Renault Kwid",
            powertrainType = PowertrainType.FUEL.name,
            tankCapacityLiters = 28.0,
            currentFuelLiters = 22.0,
            odometerKm = 42150.0
        )
        val dayOneMillis = 1764652800000L
        val dayTwoMillis = dayOneMillis - 86_400_000L
        val logs = listOf(
            FuelLog(
                id = 1L,
                createdAtMillis = dayOneMillis,
                stationName = "Ceypetco Ward Place",
                liters = 18.5,
                pricePerLiter = 340.0,
                totalCost = 6290.0,
                odometerKm = 42150.0,
                fullTank = true,
                fuelGrade = FuelGrade.PETROL_92.name,
                energyCategory = EnergyCategory.FUEL.name,
                notes = "Morning refill"
            ),
            FuelLog(
                id = 2L,
                createdAtMillis = dayTwoMillis,
                stationName = "Lanka IOC Rajagiriya",
                liters = 12.0,
                pricePerLiter = 375.0,
                totalCost = 4500.0,
                odometerKm = 41890.0,
                fullTank = false,
                fuelGrade = FuelGrade.PETROL_95.name,
                energyCategory = EnergyCategory.FUEL.name
            )
        )
        val analytics = FuelAnalytics(
            effectiveLPer100Km = 4.9,
            remainingFuelLiters = 22.0,
            tankPercentage = 0.78f,
            estimatedRangeKm = 448.0,
            activeTripFuelBurnLiters = 0.0,
            activeTripFuelCost = 0.0,
            monthlySpend = 10790.0,
            totalLitersLogged = 30.5,
            averageCostPerKm = 16.66,
            economySeries = emptyList(),
            segmentEfficiencyByLogId = emptyMap()
        )

        val report = QrReportExporter.buildFuelReportText(profile, logs, analytics)
        assertTrue(report.contains("ORYNTIQ ONE FUEL & CHARGING REPORT"))
        assertTrue(report.contains("Renault Kwid"))
        assertTrue(report.contains("LOGS BY DATE (2 total)"))
        assertTrue(report.contains("Ceypetco Ward Place"))
        assertTrue(report.contains("Lanka IOC Rajagiriya"))
        assertTrue(report.contains("Morning refill"))
        assertTrue(report.contains("Petrol 92"))

        val payload = QrReportExporter.compactReportForQr(report)
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L,
            EncodeHintType.MARGIN to 2
        )
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 320, 320, hints)
        assertEquals(320, matrix.width)
        assertEquals(320, matrix.height)
    }

    @Test
    fun `trips report categorizes by date with full details and handles long compaction`() {
        val profile = VehicleProfile(
            vehicleName = "Daihatsu Mira",
            powertrainType = PowertrainType.FUEL.name
        )
        val baseMillis = 1764652800000L
        val trips = (1..40).map { idx ->
            TripRecord(
                id = idx.toLong(),
                title = "Commute Leg $idx",
                distanceKm = 18.4,
                durationSeconds = 1920L,
                avgSpeedKmh = 34.5,
                maxSpeedKmh = 72.0,
                estimatedFuelLiters = 0.92,
                estimatedCost = 312.8,
                createdAtMillis = baseMillis - (idx * 43_200_000L)
            )
        }

        val fullReport = QrReportExporter.buildTripsReportText(profile, trips)
        assertTrue(fullReport.contains("ORYNTIQ ONE TRIPS REPORT"))
        assertTrue(fullReport.contains("TRIPS BY DATE (40 total)"))
        assertTrue(fullReport.contains("Commute Leg 1"))

        val compacted = QrReportExporter.compactReportForQr(fullReport, maxChars = 1450)
        assertTrue(compacted.length <= 1450)

        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L,
            EncodeHintType.MARGIN to 2
        )
        val matrix = QRCodeWriter().encode(compacted, BarcodeFormat.QR_CODE, 320, 320, hints)
        assertEquals(320, matrix.width)
        assertEquals(320, matrix.height)
    }

    @Test
    fun `html fuel and trips reports group by date, escape special chars, and serve via QrLocalReportServer`() {
        val profile = VehicleProfile(
            vehicleName = "Toyota Aqua <Hybrid>",
            powertrainType = PowertrainType.HYBRID.name
        )
        val logs = listOf(
            FuelLog(
                id = 1L,
                createdAtMillis = 1764652800000L,
                stationName = "Ceypetco & Co",
                liters = 15.0,
                pricePerLiter = 340.0,
                totalCost = 5100.0,
                odometerKm = 52100.0,
                fullTank = true,
                fuelGrade = FuelGrade.PETROL_92.name,
                energyCategory = EnergyCategory.FUEL.name
            )
        )
        val analytics = FuelAnalytics(
            effectiveLPer100Km = 4.1,
            remainingFuelLiters = 26.0,
            tankPercentage = 0.72f,
            estimatedRangeKm = 610.0,
            activeTripFuelBurnLiters = 0.0,
            activeTripFuelCost = 0.0,
            monthlySpend = 5100.0,
            totalLitersLogged = 15.0,
            averageCostPerKm = 13.9,
            economySeries = emptyList(),
            segmentEfficiencyByLogId = emptyMap()
        )

        val fuelHtml = QrReportExporter.buildFuelReportHtml(profile, logs, analytics)
        assertTrue(fuelHtml.contains("<!DOCTYPE html>"))
        assertTrue(fuelHtml.contains("Toyota Aqua &lt;Hybrid&gt;"))
        assertTrue(fuelHtml.contains("Ceypetco &amp; Co"))
        assertTrue(fuelHtml.contains("href=\"/report.pdf\""))

        val trips = listOf(
            TripRecord(
                id = 10L,
                title = "Galle Road Morning",
                distanceKm = 24.5,
                durationSeconds = 2100L,
                avgSpeedKmh = 42.0,
                maxSpeedKmh = 82.0,
                estimatedFuelLiters = 0.95,
                estimatedCost = 323.0,
                createdAtMillis = 1764652800000L
            )
        )
        val tripsHtml = QrReportExporter.buildTripsReportHtml(profile, trips)
        assertTrue(tripsHtml.contains("ORYNTIQ ONE Trips Telemetry Report"))
        assertTrue(tripsHtml.contains("Galle Road Morning"))
        assertTrue(tripsHtml.contains("href=\"/report.pdf\""))

        val pdfMock = "%PDF-1.4\n%DrivePulseTest".toByteArray(StandardCharsets.US_ASCII)
        val server = QrLocalReportServer(
            htmlProvider = { fuelHtml.toByteArray(StandardCharsets.UTF_8) },
            pdfProvider = { pdfMock },
            pdfFilename = "fuel_report.pdf"
        )
        val handle = server.start()
        try {
            assertNotNull(handle)
            val port = handle!!.port
            assertTrue(handle.reportUrl.startsWith("http://"))
            assertTrue(handle.reportUrl.endsWith("/report.html"))

            val qrHints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 2
            )
            val matrix = QRCodeWriter().encode(handle.reportUrl, BarcodeFormat.QR_CODE, 320, 320, qrHints)
            assertEquals(320, matrix.width)

            val htmlConn = (URL("http://127.0.0.1:$port/report.html").openConnection() as HttpURLConnection)
            assertEquals(200, htmlConn.responseCode)
            assertTrue(htmlConn.contentType.contains("text/html"))
            val body = htmlConn.inputStream.bufferedReader(StandardCharsets.UTF_8).readText()
            assertTrue(body.contains("ORYNTIQ ONE Fuel &amp; Charging Report"))
            htmlConn.disconnect()

            val pdfConn = (URL("http://127.0.0.1:$port/report.pdf").openConnection() as HttpURLConnection)
            assertEquals(200, pdfConn.responseCode)
            assertTrue(pdfConn.contentType.contains("application/pdf"))
            val bytes = pdfConn.inputStream.readBytes()
            assertEquals("%PDF-1.4\n%DrivePulseTest", String(bytes, StandardCharsets.US_ASCII))
            pdfConn.disconnect()
        } finally {
            server.stop()
        }
    }

    @Test
    fun `combined QR report attaches both fuel and trip summary reports and encodes cleanly`() {
        val profile = VehicleProfile(
            vehicleName = "Honda Vezel",
            powertrainType = PowertrainType.HYBRID.name,
            tankCapacityLiters = 40.0,
            currentFuelLiters = 28.0,
            odometerKm = 61200.0
        )
        val logs = listOf(
            FuelLog(
                id = 1L,
                createdAtMillis = 1764652800000L,
                stationName = "Ceypetco Kollupitiya",
                liters = 22.0,
                pricePerLiter = 340.0,
                totalCost = 7480.0,
                odometerKm = 61200.0,
                fullTank = true,
                fuelGrade = FuelGrade.PETROL_92.name,
                energyCategory = EnergyCategory.FUEL.name
            )
        )
        val trips = listOf(
            TripRecord(
                id = 10L,
                title = "Marine Drive Run",
                distanceKm = 32.5,
                durationSeconds = 2400L,
                avgSpeedKmh = 48.7,
                maxSpeedKmh = 84.0,
                estimatedFuelLiters = 1.45,
                estimatedCost = 493.0,
                createdAtMillis = 1764652800000L
            )
        )
        val analytics = FuelAnalytics(
            effectiveLPer100Km = 4.5,
            remainingFuelLiters = 28.0,
            tankPercentage = 0.70f,
            estimatedRangeKm = 620.0,
            activeTripFuelBurnLiters = 0.0,
            activeTripFuelCost = 0.0,
            monthlySpend = 7480.0,
            totalLitersLogged = 22.0,
            averageCostPerKm = 15.3,
            economySeries = emptyList(),
            segmentEfficiencyByLogId = emptyMap()
        )

        val combinedText = QrReportExporter.buildCombinedReportText(profile, trips, logs, analytics)
        assertTrue(combinedText.contains("[TRIP SUMMARY REPORT]"))
        assertTrue(combinedText.contains("[FUEL & ENERGY REPORT]"))
        assertTrue(combinedText.contains("Marine Drive Run"))
        assertTrue(combinedText.contains("Ceypetco Kollupitiya"))

        val combinedHtml = QrReportExporter.buildCombinedReportHtml(profile, trips, logs, analytics)
        assertTrue(combinedHtml.contains("ORYNTIQ ONE Complete Telemetry Report"))
        assertTrue(combinedHtml.contains("Trip Sessions (1 total)"))
        assertTrue(combinedHtml.contains("Fuel &amp; Charging Fill-Ups (1 total)"))

        val compacted = QrReportExporter.compactReportForQr(combinedText)
        assertTrue(compacted.contains("[TRIP SUMMARY REPORT]"))
        assertTrue(compacted.contains("[FUEL & ENERGY REPORT]"))
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L,
            EncodeHintType.MARGIN to 2
        )
        val matrix = QRCodeWriter().encode(compacted, BarcodeFormat.QR_CODE, 320, 320, hints)
        assertEquals(320, matrix.width)
        assertEquals(320, matrix.height)
    }

    @Test
    fun `offline gnss speed resolver uses doppler first, snaps drift to zero, and computes haversine fallback`() {
        // Direct Doppler m/s -> km/h conversion (20 m/s == 72 km/h)
        val doppler = TelemetryTracker.resolveSpeedKmh(
            hasSpeed = true,
            rawSpeedMps = 20f,
            prevLat = null,
            prevLon = null,
            prevTimeMs = null,
            curLat = 6.9271,
            curLon = 79.8612,
            curTimeMs = 10_000L,
            accuracyMeters = 4f
        )
        assertEquals(72.0f, doppler, 0.01f)

        // Sub-1.2 km/h GPS jitter snaps cleanly to 0
        val stationary = TelemetryTracker.resolveSpeedKmh(
            hasSpeed = true,
            rawSpeedMps = 0.25f,
            prevLat = null,
            prevLon = null,
            prevTimeMs = null,
            curLat = 6.9271,
            curLon = 79.8612,
            curTimeMs = 10_000L,
            accuracyMeters = 5f
        )
        assertEquals(0f, stationary, 0.001f)

        // Haversine displacement fallback when hasSpeed == false (~111m over 5 sec => ~80 km/h)
        val fallback = TelemetryTracker.resolveSpeedKmh(
            hasSpeed = false,
            rawSpeedMps = 0f,
            prevLat = 6.927100,
            prevLon = 79.861200,
            prevTimeMs = 10_000L,
            curLat = 6.928100,
            curLon = 79.861200,
            curTimeMs = 15_000L,
            accuracyMeters = 5f
        )
        assertTrue("Expected realistic Haversine speed near 80 km/h, got $fallback", fallback in 75f..85f)
    }

    @Test
    fun `engine efficiency heatmap metrics classify eco cruise, idle, redline, and ev accurately`() {
        val ecoCruise = computeEngineEfficiencyMetrics(
            rpm = 2200,
            maxRpm = 7000,
            speedKmh = 68f,
            baselineUsagePer100Km = 4.6,
            powertrain = PowertrainType.HYBRID,
            unitSystem = UnitSystem.METRIC
        )
        assertEquals("Optimal Eco Cruise", ecoCruise.zoneLabel)
        assertTrue(ecoCruise.scorePercent >= 76)
        assertEquals("L/100km", ecoCruise.usageUnitLabel)

        val redline = computeEngineEfficiencyMetrics(
            rpm = 6400,
            maxRpm = 7000,
            speedKmh = 120f,
            baselineUsagePer100Km = 11.5,
            powertrain = PowertrainType.FUEL,
            unitSystem = UnitSystem.METRIC
        )
        assertEquals("Redline Rich Burn", redline.zoneLabel)
        assertTrue(redline.scorePercent < ecoCruise.scorePercent)

        val evStandby = computeEngineEfficiencyMetrics(
            rpm = 0,
            maxRpm = 10000,
            speedKmh = 0f,
            baselineUsagePer100Km = 14.5,
            powertrain = PowertrainType.EV,
            unitSystem = UnitSystem.METRIC
        )
        assertEquals("Standby / Regen Ready", evStandby.zoneLabel)
        assertEquals("kWh/100km", evStandby.usageUnitLabel)
    }

    @Test
    fun `driver profile entity defaults and enum resolvers behave safely`() {
        val defaults = DriverProfile()
        assertEquals("Primary Driver", defaults.driverName)
        assertEquals(DriveModePreference.COMFORT, defaults.resolvedDriveMode)
        assertEquals(FuelGrade.PETROL_92, defaults.resolvedPreferredFuelGrade)
        assertEquals(80, defaults.preferredCruiseSpeedKmh)
        assertFalse(defaults.autoLoadDefaultRoute)
        assertEquals(0.0, defaults.totalDrivingHours, 0.001)

        val sportDriver = DriverProfile(
            driverName = "Kasun",
            preferredDriveMode = DriveModePreference.SPORT.name,
            preferredFuelGrade = FuelGrade.EV_DC_FAST.name,
            autoLoadDefaultRoute = true,
            totalDrivingHours = 18.75
        )
        assertEquals(DriveModePreference.SPORT, sportDriver.resolvedDriveMode)
        assertEquals(FuelGrade.EV_DC_FAST, sportDriver.resolvedPreferredFuelGrade)
        assertTrue(sportDriver.autoLoadDefaultRoute)
        assertEquals(18.75, sportDriver.totalDrivingHours, 0.001)
    }

    @Test
    fun `cartoon 2D vehicle visual signature mapper matches real-world models cleanly`() {
        val kwid = resolveVehicleVisualSignature("Renault Kwid")
        assertEquals(VehicleBodyStyle.HATCHBACK, kwid.bodyStyle)
        assertEquals(VehicleHeadlightStyle.SPLIT_CROSSOVER, kwid.headlightStyle)
        assertTrue(kwid.hasBlackCladding)
        assertTrue(kwid.hasRoofRails)

        val panda = resolveVehicleVisualSignature("Micro Panda")
        assertEquals(VehicleBodyStyle.HATCHBACK, panda.bodyStyle)
        assertEquals(VehicleHeadlightStyle.ROUND_PROJECTOR, panda.headlightStyle)

        val pandaCross = resolveVehicleVisualSignature("Micro Panda Cross")
        assertEquals(VehicleBodyStyle.CROSSOVER, pandaCross.bodyStyle)
        assertEquals(VehicleHeadlightStyle.ROUND_PROJECTOR, pandaCross.headlightStyle)
        assertTrue(pandaCross.hasBlackCladding)
        assertTrue(pandaCross.hasRoofRails)

        val mira = resolveVehicleVisualSignature("Daihatsu Mira")
        assertEquals(VehicleBodyStyle.HATCHBACK, mira.bodyStyle)
        assertEquals(VehicleHeadlightStyle.ROUND_PROJECTOR, mira.headlightStyle)
        assertTrue(mira.hasRearSpoiler)

        val wagonR = resolveVehicleVisualSignature("Suzuki WagonR")
        assertEquals(VehicleBodyStyle.TALL_WAGON, wagonR.bodyStyle)
        assertEquals(VehicleHeadlightStyle.BLOCK_CHROME, wagonR.headlightStyle)
        assertEquals(VehicleTaillightStyle.VERTICAL_PILLAR, wagonR.taillightStyle)

        val vezel = resolveVehicleVisualSignature("Honda Vezel")
        assertEquals(VehicleBodyStyle.CROSSOVER, vezel.bodyStyle)
        assertEquals(VehicleTaillightStyle.C_BOOMERANG, vezel.taillightStyle)
        assertTrue(vezel.hasRearSpoiler)

        val prado = resolveVehicleVisualSignature("Toyota Land Cruiser Prado")
        assertEquals(VehicleBodyStyle.SUV_4X4, prado.bodyStyle)
        assertTrue(prado.hasRearSpareTire)
        assertTrue(prado.hasBlackCladding)

        val hilux = resolveVehicleVisualSignature("Toyota Hilux")
        assertEquals(VehicleBodyStyle.PICKUP, hilux.bodyStyle)
        assertTrue(hilux.hasPickupRollBar)
        assertTrue(hilux.hasBlackCladding)

        val atto3 = resolveVehicleVisualSignature("BYD Atto 3")
        assertEquals(PowertrainType.EV, atto3.powertrain)
        assertEquals(VehicleTaillightStyle.LED_LIGHTBAR, atto3.taillightStyle)
    }

    @Test
    fun `telemetry room cache entity and interruption speed hold preserve smooth transitions`() {
        val cached = TelemetryCacheEntity(
            speedKmh = 64f,
            rpm = 2150,
            tankPercentage = 0.78f,
            remainingFuelLiters = 31.2
        )
        assertEquals(1, cached.id)
        assertEquals(64f, cached.speedKmh, 0.01f)
        assertEquals(0.78f, cached.tankPercentage, 0.001f)
        assertEquals(31.2, cached.remainingFuelLiters, 0.001)

        // Within 4.5s sensor dropout window -> speed holds smoothly
        val (heldSpeed, heldFlag) = TelemetryTracker.resolveInterruptionSpeed(
            currentSpeedKmh = 64f,
            elapsedSinceFixMs = 2000L
        )
        assertEquals(64f, heldSpeed, 0.01f)
        assertTrue(heldFlag)

        // Between 4.5s and 10s -> smooth gentle decay (0.72x)
        val (decayingSpeed, decayFlag) = TelemetryTracker.resolveInterruptionSpeed(
            currentSpeedKmh = 60f,
            elapsedSinceFixMs = 7250L
        )
        assertEquals(43.2f, decayingSpeed, 0.1f)
        assertTrue(decayFlag)

        // Past 10s without fix -> smoothly drops to 0
        val (timedOutSpeed, timedOutFlag) = TelemetryTracker.resolveInterruptionSpeed(
            currentSpeedKmh = 60f,
            elapsedSinceFixMs = 10_500L
        )
        assertEquals(0f, timedOutSpeed, 0.001f)
        assertTrue(timedOutFlag)
    }

    @Test
    fun `qr server rejects emulator NAT or VPN interfaces and handles HEAD and favicon cleanly`() {
        assertFalse(QrLocalReportServer.isPhoneReachableIpv4("eth0", "10.0.2.15"))
        assertFalse(QrLocalReportServer.isPhoneReachableIpv4("eth0", "10.0.3.2"))
        assertFalse(QrLocalReportServer.isPhoneReachableIpv4("tun0", "192.168.1.40"))
        assertFalse(QrLocalReportServer.isPhoneReachableIpv4("rmnet0", "192.168.1.40"))
        assertFalse(QrLocalReportServer.isPhoneReachableIpv4("wlan0", "169.254.10.5"))
        assertFalse(QrLocalReportServer.isPhoneReachableIpv4("wlan0", "100.64.0.1"))
        assertFalse(QrLocalReportServer.isPhoneReachableIpv4("lo", "127.0.0.1"))

        assertTrue(QrLocalReportServer.isPhoneReachableIpv4("wlan0", "192.168.1.50"))
        assertTrue(QrLocalReportServer.isPhoneReachableIpv4("ap0", "192.168.43.1"))
        assertTrue(QrLocalReportServer.isPhoneReachableIpv4("eth0", "172.16.0.12"))

        val server = QrLocalReportServer(
            htmlProvider = { "<html><body>OK</body></html>".toByteArray(StandardCharsets.UTF_8) },
            pdfProvider = { "%PDF-1.4".toByteArray(StandardCharsets.US_ASCII) }
        )
        val handle = server.start()
        try {
            assertNotNull(handle)
            val port = handle!!.port
            assertEquals("http://127.0.0.1:$port/report.html", handle.localReportUrl)

            val headConn = (URL("http://127.0.0.1:$port/report.html").openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
            }
            assertEquals(200, headConn.responseCode)
            assertTrue(headConn.getHeaderField("Content-Length").toInt() > 0)
            assertEquals(0, headConn.inputStream.readBytes().size)
            headConn.disconnect()

            val faviconConn = (URL("http://127.0.0.1:$port/favicon.ico").openConnection() as HttpURLConnection)
            assertEquals(204, faviconConn.responseCode)
            faviconConn.disconnect()

            // Speculative empty connection (0 bytes) closes gracefully without crashing server
            java.net.Socket("127.0.0.1", port).use { emptySock ->
                emptySock.shutdownOutput()
            }

            // LF-only terminated HTTP request (\n\n) responds immediately without waiting for timeout
            val lfResp = java.net.Socket("127.0.0.1", port).use { sock ->
                sock.soTimeout = 2000
                sock.getOutputStream().write("GET /report.html HTTP/1.1\nHost: localhost\n\n".toByteArray())
                sock.getOutputStream().flush()
                sock.getInputStream().bufferedReader().readText()
            }
            assertTrue(lfResp.contains("HTTP/1.1 200 OK"))
            assertTrue(lfResp.contains("<html><body>OK</body></html>"))
        } finally {
            server.stop()
        }
    }
}
