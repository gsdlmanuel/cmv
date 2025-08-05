from django.shortcuts import render, redirect
from django.contrib.auth.forms import UserCreationForm
from django.urls import reverse_lazy
from django.views import generic


from django.contrib.auth.mixins import LoginRequiredMixin
from .forms import PhotoForm
from .models import Photo


class SignUpView(generic.CreateView):
    form_class = UserCreationForm
    success_url = reverse_lazy("login")
    template_name = "registration/signup.html"


class PhotoUploadView(LoginRequiredMixin, generic.CreateView):
    model = Photo
    form_class = PhotoForm
    template_name = 'photos/upload.html'
    success_url = reverse_lazy('home')  # I will create this url later

    def form_valid(self, form):
        form.instance.author = self.request.user
        return super().form_valid(form)


class PhotoFeedView(generic.ListView):
    model = Photo
    template_name = 'photos/feed.html'
    context_object_name = 'photos'
    ordering = ['-uploaded_at']
