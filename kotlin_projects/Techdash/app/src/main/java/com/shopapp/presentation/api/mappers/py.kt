package com.shopapp.presentation.api.mappers

def build_media_url(relative_path: str | None) -> str | None:
if not relative_path:
return None
return f"{settings.MEDIA_URL}/{relative_path}"   # MEDIA_URL = "/media"