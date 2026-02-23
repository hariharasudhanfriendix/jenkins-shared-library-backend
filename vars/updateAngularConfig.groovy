def call() {
    sh '''
cat <<EOF > dist/homeplus/browser/assets/config.json
{
  "apiUrl": "https://api.gateway.homeplus.services",
  "ccavenueUrl": "https://secure.ccavenue.com/transaction/transaction.do?command=initiateTransaction",
  "chatUrl": "http://15.235.186.137:30008"
}
EOF
    '''
}