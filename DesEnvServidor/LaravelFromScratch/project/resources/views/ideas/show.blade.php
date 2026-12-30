<x-layout>
    <div class="card bg-neutral p-6">
        <div class="">
            {{ $idea->description }}
        </div>

        <div class="mt-6">
            <a href="/ideas/{{$idea->id}}/edit" type="submit" class="btn">
                Edit
            </a>
        </div>
    </div>
</x-layout>
