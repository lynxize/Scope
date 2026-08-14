architectury {
	common((property("enabled_platforms") as String).split(","))
}

dependencies {
	// I know it says "-fabric" but that's apparently the proper version
	// See YACL 3.4 changelog
	compileOnly("dev.isxander:yet-another-config-lib:${property("yacl_version")}-fabric")

	// We depend on fabric loader here to use the fabric @Environment annotations and get the mixin dependencies
	// Do NOT use other classes from fabric loader - Architectury Template
	implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")

	implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:${property("kotlinx_json_version")}")
}

// todo: this shouldn't be needed, figure out why it's trying to add so many entries
tasks.shadowJar {
	isZip64 = true
}