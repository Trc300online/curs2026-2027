@props([
    'name' => 'required'
])

{{-- @if($errors->has($name))--}}
@error($name)
    <p class="text-xs text-error mt-1">{{$errors->first('description')}}</p>
@enderror
{{-- @endif --}}
