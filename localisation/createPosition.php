<?php
if ($_SERVER["REQUEST_METHOD"] == "POST") {
    include_once 'service/PositionService.php';

    $latitude     = isset($_POST['latitude'])      ? $_POST['latitude']      : null;
    $longitude    = isset($_POST['longitude'])     ? $_POST['longitude']     : null;
    $datePosition = isset($_POST['date_position']) ? $_POST['date_position'] : null;
    $imei         = isset($_POST['imei'])          ? $_POST['imei']          : null;

    $service  = new PositionService();
    $position = new Position(null, $latitude, $longitude, $datePosition, $imei);
    $service->create($position);

    echo "Position enregistrée avec succès";
}
?>