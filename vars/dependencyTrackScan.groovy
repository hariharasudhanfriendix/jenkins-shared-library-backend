def call() {
    dependencyTrackPublisher(
        artifact: 'bom.json',
        projectName: 'hps-ui',
        projectVersion: '0.0.1',
        synchronous: true,
        dependencyTrackApiKey: 'dep'
    )
}