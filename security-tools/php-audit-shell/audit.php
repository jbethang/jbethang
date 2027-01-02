<?php
declare(strict_types=1);

/**
 * CH1N PHP Audit Shell — local, read-only PHP configuration review.
 * Developer: CH1N CY63R
 */
if (PHP_SAPI !== 'cli') {
    http_response_code(403);
    exit;
}

function auditRows(): array
{
    // Session cookie settings describe HTTPS applications, not CLI sessions.
    $checks = [
        'display_errors' => [false, 'Disable public error display in production.'],
        'log_errors' => [true, 'Enable error logging in production.'],
        'allow_url_include' => [false, 'Keep remote file inclusion disabled.'],
        'expose_php' => [false, 'Consider hiding the PHP version header.'],
        'session.cookie_httponly' => [true, 'Protect session cookies from client-side scripts.'],
        'session.cookie_secure' => [true, 'For HTTPS applications, send session cookies securely.'],
        'session.use_strict_mode' => [true, 'Reject uninitialized session identifiers.'],
        'session.use_only_cookies' => [true, 'Prefer cookies to URL session identifiers.'],
    ];
    $rows = [];
    foreach ($checks as $key => [$expected, $advice]) {
        $value = ini_get($key);
        if ($value === false) {
            $rows[] = [$key, 'n/a', 'N/A', 'Directive unavailable in this runtime.'];
            continue;
        }
        $enabled = in_array(strtolower(trim($value)), ['1', 'on', 'yes', 'true'], true);
        $rows[] = [$key, $enabled ? 'On' : 'Off', $enabled === $expected ? 'OK' : 'REVIEW', $advice];
    }
    return $rows;
}

function showAudit(): void
{
    echo PHP_EOL . "PHP CLI configuration review" . PHP_EOL;
    echo str_repeat('-', 66) . PHP_EOL;
    printf("%-30s %-8s %s\n", "Directive", "Value", "Status");
    $review = 0;
    foreach (auditRows() as [$key, $value, $status, $advice]) {
        printf("%-30s %-8s %s\n", $key, $value, $status);
        if ($status === 'REVIEW') {
            echo "  " . $advice . PHP_EOL;
            $review++;
        }
    }
    echo str_repeat('-', 66) . PHP_EOL;
    echo "Items to review: " . $review . PHP_EOL;
    echo "CLI settings may differ from Apache/PHP-FPM. REVIEW is advisory, not proof of a vulnerability." . PHP_EOL;
}

function showInfo(): void
{
    echo 'PHP version: ' . PHP_VERSION . PHP_EOL;
    echo 'OS family:   ' . PHP_OS_FAMILY . PHP_EOL;
    echo 'Runtime:     ' . PHP_SAPI . PHP_EOL;
    echo 'OpenSSL:     ' . (extension_loaded('openssl') ? 'available' : 'not loaded') . PHP_EOL;
}

function showHelp(): void
{
    echo "Commands: info, audit, help, exit" . PHP_EOL;
    echo "Non-interactive: php audit.php --info | --audit | --help" . PHP_EOL;
}

function runCommand(string $command): bool
{
    switch ($command) {
        case 'info':
            showInfo();
            break;
        case 'audit':
            showAudit();
            break;
        case 'help':
            showHelp();
            break;
        case 'exit':
        case 'quit':
            return false;
        case '':
            break;
        default:
            echo "Unknown command. Type help." . PHP_EOL;
    }
    return true;
}

if ($argc > 1) {
    if ($argc !== 2 || !in_array($argv[1], ['--info', '--audit', '--help'], true)) {
        fwrite(STDERR, "Invalid arguments. Use --help.\n");
        exit(2);
    }
    runCommand(substr($argv[1], 2));
    exit(0);
}

echo "=====================================" . PHP_EOL;
echo "  CH1N PHP AUDIT SHELL | Read-only" . PHP_EOL;
echo "  Developer: CH1N CY63R" . PHP_EOL;
echo "=====================================" . PHP_EOL;
showHelp();
while (true) {
    echo "CH1N> ";
    $line = fgets(STDIN);
    if ($line === false || !runCommand(strtolower(trim($line)))) {
        echo PHP_EOL . "Session closed." . PHP_EOL;
        break;
    }
}
