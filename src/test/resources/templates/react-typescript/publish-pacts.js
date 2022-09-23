const program = require('commander');
const axios = require('axios');
const fs = require('fs');
const path = require('path');
const url = require('url');

program
    .requiredOption('--url <url>', 'URL of judge-d')
    .requiredOption('--serviceVersion <version>', 'Version of service for which contracts are published')
    .requiredOption('--dir <dir>', 'Path to directory with contract file(s)', 'pact/pacts')
;

program.parse(process.argv);

const dirPath = path.resolve(__dirname, program.dir);
const files = fs.readdirSync(dirPath);
const pactFiles = files.filter(file => path.extname(file) === '.json').map(file => path.resolve(dirPath, file));

console.log('Found %i pact file(s) in %s', pactFiles.length, dirPath);

const contract = {
    capabilities: {},
    expectations: {}
};

const consumers = [];

for (pactFile of pactFiles) {

    console.log('Processing %s', pactFile);

    const pact = JSON.parse(fs.readFileSync(pactFile, 'utf8'));
    const {consumer, provider} = pact;

    console.log('Found pact %s » %s', consumer.name, provider.name);

    consumers.push(consumer.name);

    contract.expectations[provider.name] = {
        rest: {
            mimeType: "application/json",
            value: JSON.stringify(pact),
        }
    }
}


const uniqueConsumers = consumers.filter((value, index, arr) => arr.indexOf(value) === index);

if (uniqueConsumers.size > 1) {
    console.error('Publishing contracts for multiple consumer is not supported. Got: %s', uniqueConsumers.join(','));
    process.exit(1)
}

const consumer = consumers[0];

(async() => {
    console.log(consumer, program.serviceVersion);
    const requestUrl = url.resolve(program.url, path.join('/contracts/services/', consumer, '/versions/', program.serviceVersion));
    console.log('Publishing contracts to %s', requestUrl);
    const result = await axios.post(requestUrl, contract);
    console.log('Published contract with status %i', result.status);
    process.exit()
})().catch((e) => {
    console.error(e);
    process.exit(1)
});

