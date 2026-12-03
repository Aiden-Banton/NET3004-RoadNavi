#!/usr/bin/env zsh

javac ./src/* -d ./dst

cd ./dst
java network
