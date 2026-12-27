<?php

use Illuminate\Support\Facades\Route;

//Route::view('/', 'welcome')->name('home');

Route::get('/', function () {
    $ideas = session()->get('ideas', []);

    return view('ideas', [
        'ideas' => $ideas
    ]);
});

Route::post('/ideas', function () {
    $idea = request("idea");

    session()->push('ideas', $idea);

    return redirect('/');
});


// Temporal
Route::get("/delete-ideas", function () {
    session()->forget('ideas');

    return redirect('/');
});
