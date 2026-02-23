def call() {
    def decision = input(
        message: 'Proceed with deployment?',
        parameters: [
            choice(name: 'CONFIRM',
                   choices: ['NO', 'YES'],
                   description: 'Select YES to continue')
        ]
    )

    if (decision != 'YES') {
        error "Deployment aborted by user"
    }
}