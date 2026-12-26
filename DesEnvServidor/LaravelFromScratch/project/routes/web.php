<?php

use Illuminate\Support\Facades\Route;

//Route::view('/', 'welcome')->name('home');

Route::view('/', 'welcome');
Route::view('/about', 'about');
Route::view('/contact', 'contact');
