<?php

use Illuminate\Support\Facades\Route;

//Route::view('/', 'welcome')->name('home');

Route::view('/', 'welcome', [
    'greeting' => 'Hello',
    'person' => request('person', 'World'),
    'tasks' => [
        'Go to the market',
        'Walk the dog',
        'Watch a video tutorial'
    ]
]);
