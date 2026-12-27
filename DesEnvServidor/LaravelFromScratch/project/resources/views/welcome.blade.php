<x-layout>
    {{ $greeting }}, {{ $person }}
{{--    @foreach($tasks as $task)--}}
{{--        <li>{{ $task }}</li>--}}
{{--    @endforeach--}}

{{--    @unless(count($tasks))--}}
{{--        <p>There are no active tasks.</p>--}}
{{--    @endunless--}}

    @forelse($tasks as $task)
        <li>{{ $task }}</li>
    @empty
        <p>There are no active tasks.</p>
    @endforelse
</x-layout>
