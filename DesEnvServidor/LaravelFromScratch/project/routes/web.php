<?php

use App\Models\Idea;
use Illuminate\Support\Facades\Route;

//Route::view('/', 'welcome')->name('home');

Route::get('/', function () {
   $ideas = Idea::query()->when(request('state'), function ($query, $state) {
       $query->where('state', $state);
   })->get();

    return view('ideas', [
        'ideas' => $ideas
    ]);
});

Route::post('/ideas', function () {

    Idea::create([
        'description' => request("idea"),
        'state' => 'pending',
    ]);

    return redirect('/');
});


// Temporal
Route::get("/delete-ideas", function () {
    session()->forget('ideas');

    return redirect('/');
});
