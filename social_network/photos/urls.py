from django.urls import path
from .views import SignUpView, PhotoUploadView, PhotoFeedView

urlpatterns = [
    path("", PhotoFeedView.as_view(), name="home"),
    path("signup/", SignUpView.as_view(), name="signup"),
    path("upload/", PhotoUploadView.as_view(), name="photo_upload"),
]
