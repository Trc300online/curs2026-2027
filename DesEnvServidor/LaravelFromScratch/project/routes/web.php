<?php

use Illuminate\Support\Facades\Route;

//Route::view('/', 'welcome')->name('home');

Route::view('/', 'welcome', [
    'greeting' => 'Hello',
    'person' => request('person', 'World'),
]);
