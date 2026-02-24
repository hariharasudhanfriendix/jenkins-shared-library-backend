def call() {

    def pkg = readJSON file: 'package.json'

    return [
        NAME    : pkg.name,
        VERSION : pkg.version
    ]
}