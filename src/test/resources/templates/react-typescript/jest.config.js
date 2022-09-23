const IS_CI = Boolean(process.env.CI);

module.exports = {
    collectCoverage: IS_CI,
    collectCoverageFrom : [
        "./src/**/*.{js,jsx,ts,tsx}",
        "!./src/**/*.d.ts"
    ],
    moduleNameMapper: {
        "\\.(css|less)$": "identity-obj-proxy"
    },
    reporters: IS_CI ?
        ['default', 'jest-junit', 'jest-sonar'] :
        ['default', 'jest-junit'],
    "transformIgnorePatterns": [
        // Change MODULE_NAME_HERE to your module that isn't being compiled
        "/node_modules/(?!lodash-es).+\\.js$"
    ]
};
